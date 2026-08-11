"use client";

import { StatusBadge } from "@/components/StatusBadge";
import type { SubmissionResult } from "@/lib/schemas";

export function ResultPanel({ result, isPending }: { result: SubmissionResult | null; isPending: boolean }) {
  if (isPending) {
    return (
      <div className="flex h-full items-center gap-2 p-4 font-mono text-sm text-text-muted">
        <span className="h-2 w-2 animate-pulse rounded-full bg-accent" />
        Running against the judge...
      </div>
    );
  }

  if (!result) {
    return (
      <div className="flex h-full items-center p-4 text-sm text-text-faint">
        Run your code to see results here.
      </div>
    );
  }

  return (
    <div className="h-full space-y-3 overflow-auto p-4">
      <div className="flex items-center gap-3">
        <StatusBadge status={result.status} />
        <span className="font-mono text-xs text-text-muted">
          {result.passedTests}/{result.totalTests} tests passed
        </span>
      </div>

      <div className="flex gap-4 font-mono text-xs text-text-muted">
        {result.runtimeMs != null && <span>Runtime: {result.runtimeMs}ms</span>}
        {result.memoryKb != null && <span>Memory: {Math.round(result.memoryKb / 1024)}MB</span>}
      </div>

      {result.stderr && (
        <pre className="gutter-rule whitespace-pre-wrap rounded-lg bg-canvas p-3 font-mono text-xs text-danger">
          {result.stderr}
        </pre>
      )}
    </div>
  );
}
