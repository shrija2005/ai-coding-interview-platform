"use client";

import { api } from "@/lib/api-client";
import type { InterviewMode, InterviewSession } from "@/lib/schemas";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

export function useInterviewSession(id: string | null) {
  return useQuery({
    queryKey: ["interview", id],
    queryFn: () => api.get<InterviewSession>(`/api/v1/interviews/${id}`),
    enabled: Boolean(id),
  });
}

export function useStartInterview() {
  return useMutation({
    mutationFn: (mode: InterviewMode) => api.post<InterviewSession>("/api/v1/interviews", { mode }),
  });
}

export function useSubmitInterviewAnswer() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, answer }: { id: string; answer: string }) =>
      api.post<InterviewSession>(`/api/v1/interviews/${id}/answers`, { answer }),
    onSuccess: (data) => queryClient.setQueryData(["interview", data.id], data),
  });
}

export function useEndInterview() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => api.post<InterviewSession>(`/api/v1/interviews/${id}/end`),
    onSuccess: (data) => queryClient.setQueryData(["interview", data.id], data),
  });
}
