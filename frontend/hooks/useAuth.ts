"use client";

import { useAuthStore } from "@/store/authStore";
import { api, ApiError } from "@/lib/api-client";
import type { LoginInput, SignupInput } from "@/lib/schemas";
import { useMutation } from "@tanstack/react-query";
import { useRouter } from "next/navigation";

interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  userId: string;
  email: string;
  role: string;
}

export function useIsAuthenticated() {
  return useAuthStore((s) => Boolean(s.accessToken));
}

export function useCurrentUser() {
  return useAuthStore((s) => ({ userId: s.userId, email: s.email, role: s.role }));
}

export function useLogin() {
  const setSession = useAuthStore((s) => s.setSession);
  const router = useRouter();

  return useMutation<AuthResponse, ApiError, LoginInput>({
    mutationFn: (input) => api.post<AuthResponse>("/api/v1/auth/login", input, { skipAuth: true }),
    onSuccess: (data) => {
      setSession(data);
      router.push("/dashboard");
    },
  });
}

export function useSignup() {
  const setSession = useAuthStore((s) => s.setSession);
  const router = useRouter();

  return useMutation<AuthResponse, ApiError, SignupInput>({
    mutationFn: (input) => api.post<AuthResponse>("/api/v1/auth/signup", input, { skipAuth: true }),
    onSuccess: (data) => {
      setSession(data);
      router.push("/dashboard");
    },
  });
}

export function useLogout() {
  const { clearSession, refreshToken } = useAuthStore();
  const router = useRouter();

  return () => {
    if (refreshToken) {
      api.post("/api/v1/auth/logout", { refreshToken }).catch(() => {
        // logout is best-effort client-side regardless of server response
      });
    }
    clearSession();
    router.push("/login");
  };
}
