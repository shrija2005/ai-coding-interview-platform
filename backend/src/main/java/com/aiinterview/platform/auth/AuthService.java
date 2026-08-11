package com.aiinterview.platform.auth;

import com.aiinterview.platform.auth.dto.AuthResponse;
import com.aiinterview.platform.auth.dto.LoginRequest;
import com.aiinterview.platform.auth.dto.SignupRequest;
import com.aiinterview.platform.auth.entity.RefreshToken;
import com.aiinterview.platform.auth.entity.User;
import com.aiinterview.platform.auth.repository.RefreshTokenRepository;
import com.aiinterview.platform.auth.repository.UserRepository;
import com.aiinterview.platform.common.exception.ApiException;
import com.aiinterview.platform.config.AppProperties;
import com.aiinterview.platform.config.JwtService;
import com.aiinterview.platform.users.entity.Profile;
import com.aiinterview.platform.users.repository.ProfileRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AppProperties appProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(UserRepository userRepository,
                        ProfileRepository profileRepository,
                        RefreshTokenRepository refreshTokenRepository,
                        PasswordEncoder passwordEncoder,
                        AuthenticationManager authenticationManager,
                        JwtService jwtService,
                        AppProperties appProperties) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.appProperties = appProperties;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw ApiException.conflict("EMAIL_TAKEN", "An account with this email already exists");
        }

        String hash = passwordEncoder.encode(request.password());
        String verificationToken = randomToken();
        User user = User.createLocal(request.email(), hash, verificationToken);
        user = userRepository.save(user);

        Profile profile = Profile.forUser(user, request.displayName());
        profileRepository.save(profile);

        // TODO(phase 3+): send verification email via Resend. Not blocking signup for the MVP slice.

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> ApiException.unauthorized("INVALID_CREDENTIALS", "Invalid email or password"));

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        String hash = hashToken(rawRefreshToken);
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> ApiException.unauthorized("INVALID_REFRESH_TOKEN", "Refresh token is invalid"));

        if (!stored.isValid()) {
            throw ApiException.unauthorized("EXPIRED_REFRESH_TOKEN", "Refresh token has expired or was revoked");
        }

        stored.setRevoked(true); // rotate: old token is single-use

        return issueTokens(stored.getUser());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        String hash = hashToken(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(hash).ifPresent(t -> t.setRevoked(true));
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user);

        String rawRefreshToken = randomToken();
        String hash = hashToken(rawRefreshToken);
        Instant expiresAt = Instant.now().plusSeconds(appProperties.jwt().refreshTokenTtlDays() * 86400);
        refreshTokenRepository.save(new RefreshToken(user, hash, expiresAt));

        return new AuthResponse(accessToken, rawRefreshToken, user.getId(), user.getEmail(), user.getRole().name());
    }

    private String randomToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String rawToken) {
        // Refresh tokens are high-entropy random values (32 random bytes), not user passwords,
        // so we need a fast, deterministic hash for exact-match DB lookups rather than bcrypt
        // (which is intentionally slow and salted differently on every call). HMAC-SHA256 keyed
        // with the JWT secret gives lookup-friendly, non-reversible storage.
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(appProperties.jwt().secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] result = mac.doFinal(rawToken.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(result);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash refresh token", e);
        }
    }
}
