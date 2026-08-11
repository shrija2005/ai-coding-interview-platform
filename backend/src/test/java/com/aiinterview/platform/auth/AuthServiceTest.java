package com.aiinterview.platform.auth;

import com.aiinterview.platform.auth.dto.AuthResponse;
import com.aiinterview.platform.auth.dto.LoginRequest;
import com.aiinterview.platform.auth.dto.SignupRequest;
import com.aiinterview.platform.auth.entity.Role;
import com.aiinterview.platform.auth.entity.User;
import com.aiinterview.platform.auth.repository.RefreshTokenRepository;
import com.aiinterview.platform.auth.repository.UserRepository;
import com.aiinterview.platform.common.exception.ApiException;
import com.aiinterview.platform.config.AppProperties;
import com.aiinterview.platform.config.JwtService;
import com.aiinterview.platform.users.repository.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock ProfileRepository profileRepository;
    @Mock RefreshTokenRepository refreshTokenRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AuthenticationManager authenticationManager;
    @Mock JwtService jwtService;

    AuthService authService;

    @BeforeEach
    void setUp() throws Exception {
        AppProperties.Jwt jwtProps = new AppProperties.Jwt("test-secret-value-not-for-production-use-only", 15, 7);
        AppProperties appProperties = new AppProperties(null, jwtProps, null, null, null);
        authService = new AuthService(userRepository, profileRepository, refreshTokenRepository,
                passwordEncoder, authenticationManager, jwtService, appProperties);
    }

    @Test
    void signup_throwsConflict_whenEmailAlreadyExists() {
        when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);

        SignupRequest request = new SignupRequest("taken@example.com", "password123", "Jane Doe");

        assertThatThrownBy(() -> authService.signup(request))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("already exists");

        verify(userRepository, never()).save(any());
    }

    @Test
    void signup_createsUserAndIssuesTokens_whenEmailIsNew() {
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        User savedUser = userWithId("new@example.com");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtService.generateAccessToken(any())).thenReturn("access-token");

        SignupRequest request = new SignupRequest("new@example.com", "password123", "Jane Doe");

        AuthResponse response = authService.signup(request);

        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.email()).isEqualTo("new@example.com");
        assertThat(response.refreshToken()).isNotBlank();
        verify(profileRepository).save(any());
        verify(refreshTokenRepository).save(any());
    }

    @Test
    void login_throwsUnauthorized_whenUserNotFoundAfterAuthentication() {
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        LoginRequest request = new LoginRequest("ghost@example.com", "password123");

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(ApiException.class);
    }

    private User userWithId(String email) {
        User user = User.createLocal(email, "hashed", "verify-token");
        setField(user, "id", java.util.UUID.randomUUID());
        return user;
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
