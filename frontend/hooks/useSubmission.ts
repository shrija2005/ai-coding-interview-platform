"use client";

import { api } from "@/lib/api-client";
import type { PageResponse, SubmissionResult } from "@/lib/schemas";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";

interface RunOrSubmitInput {
  slug: string;
  language: string;
  sourceCode: string;
}

export function useRunCode() {
  return useMutation({
    mutationFn: ({ slug, ...body }: RunOrSubmitInput) =>
      api.post<SubmissionResult>(`/api/v1/problems/${slug}/submissions/run`, body),
  });
}

export function useSubmitCode() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ slug, ...body }: RunOrSubmitInput) =>
      api.post<SubmissionResult>(`/api/v1/problems/${slug}/submissions`, body),
    onSuccess: (_data, variables) => {
      queryClient.invalidateQueries({ queryKey: ["submissions", variables.slug] });
    },
  });
}

export function useSubmissionHistory(slug: string) {
  return useQuery({
    queryKey: ["submissions", slug],
    queryFn: () => api.get<PageResponse<SubmissionResult>>(`/api/v1/problems/${slug}/submissions`),
    enabled: Boolean(slug),
  });
}
