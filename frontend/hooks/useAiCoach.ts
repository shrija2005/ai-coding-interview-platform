"use client";

import { api } from "@/lib/api-client";
import type { AiTextResponse } from "@/lib/schemas";
import { useMutation } from "@tanstack/react-query";

interface ExplainOrComplexityInput {
  language: string;
  sourceCode: string;
}

interface ReviewOrEdgeCasesInput extends ExplainOrComplexityInput {
  problemDescription?: string;
}

export function useExplainCode() {
  return useMutation({
    mutationFn: (input: ExplainOrComplexityInput) =>
      api.post<AiTextResponse>("/api/v1/ai/coach/explain", input),
  });
}

export function useReviewCode() {
  return useMutation({
    mutationFn: (input: ReviewOrEdgeCasesInput) =>
      api.post<AiTextResponse>("/api/v1/ai/coach/review", input),
  });
}

export function useExplainComplexity() {
  return useMutation({
    mutationFn: (input: ExplainOrComplexityInput) =>
      api.post<AiTextResponse>("/api/v1/ai/coach/complexity", input),
  });
}

export function useGenerateEdgeCases() {
  return useMutation({
    mutationFn: (input: ReviewOrEdgeCasesInput) =>
      api.post<AiTextResponse>("/api/v1/ai/coach/edge-cases", input),
  });
}
