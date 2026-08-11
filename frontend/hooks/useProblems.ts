"use client";

import { api } from "@/lib/api-client";
import type { Difficulty, PageResponse, ProblemDetail, ProblemSummary } from "@/lib/schemas";
import { useQuery } from "@tanstack/react-query";

export function useProblemList(filters: { difficulty?: Difficulty; tag?: string; company?: string; page?: number }) {
  const params = new URLSearchParams();
  if (filters.difficulty) params.set("difficulty", filters.difficulty);
  if (filters.tag) params.set("tag", filters.tag);
  if (filters.company) params.set("company", filters.company);
  params.set("page", String(filters.page ?? 0));
  params.set("size", "20");

  return useQuery({
    queryKey: ["problems", filters],
    queryFn: () => api.get<PageResponse<ProblemSummary>>(`/api/v1/problems?${params.toString()}`, { skipAuth: true }),
  });
}

export function useProblemDetail(slug: string) {
  return useQuery({
    queryKey: ["problem", slug],
    queryFn: () => api.get<ProblemDetail>(`/api/v1/problems/${slug}`, { skipAuth: true }),
    enabled: Boolean(slug),
  });
}
