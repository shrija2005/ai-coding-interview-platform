"use client";

import { TopNav } from "@/components/layout/TopNav";
import { DifficultyBadge } from "@/components/DifficultyBadge";
import { Card } from "@/components/ui/Card";
import { useProblemList } from "@/hooks/useProblems";
import type { Difficulty } from "@/lib/schemas";
import { useState } from "react";
import Link from "next/link";
import { cn } from "@/lib/utils";

const difficultyFilters: { label: string; value: Difficulty | undefined }[] = [
  { label: "All", value: undefined },
  { label: "Easy", value: "EASY" },
  { label: "Medium", value: "MEDIUM" },
  { label: "Hard", value: "HARD" },
];

export default function ProblemsPage() {
  const [difficulty, setDifficulty] = useState<Difficulty | undefined>(undefined);
  const { data, isLoading, isError } = useProblemList({ difficulty });

  return (
    <div className="min-h-screen bg-canvas">
      <TopNav />
      <main className="mx-auto max-w-5xl px-6 py-10">
        <h1 className="text-2xl font-semibold text-text-primary">Problems</h1>
        <p className="mt-1 text-sm text-text-muted">Filter by difficulty and start solving.</p>

        <div className="mt-6 flex gap-2">
          {difficultyFilters.map((f) => (
            <button
              key={f.label}
              onClick={() => setDifficulty(f.value)}
              className={cn(
                "rounded-full border px-3 py-1 text-sm transition-colors",
                difficulty === f.value
                  ? "border-accent bg-accent/10 text-accent"
                  : "border-border-subtle text-text-muted hover:border-border-strong"
              )}
            >
              {f.label}
            </button>
          ))}
        </div>

        <div className="mt-6 divide-y divide-border-subtle overflow-hidden rounded-xl border border-border-subtle">
          {isLoading && <div className="p-6 text-sm text-text-muted">Loading problems...</div>}
          {isError && (
            <div className="p-6 text-sm text-danger">
              Couldn&apos;t load problems. Make sure the API is running and reachable.
            </div>
          )}
          {data?.data.length === 0 && (
            <div className="p-6 text-sm text-text-muted">No problems match this filter yet.</div>
          )}
          {data?.data.map((problem) => (
            <Link
              key={problem.id}
              href={`/arena/${problem.slug}`}
              className="flex items-center justify-between bg-surface px-5 py-4 transition-colors hover:bg-surface-raised"
            >
              <div>
                <p className="font-medium text-text-primary">{problem.title}</p>
                <div className="mt-1 flex gap-1.5">
                  {problem.tags.slice(0, 3).map((tag) => (
                    <span key={tag} className="font-mono text-xs text-text-faint">
                      #{tag}
                    </span>
                  ))}
                </div>
              </div>
              <DifficultyBadge difficulty={problem.difficulty} />
            </Link>
          ))}
        </div>
      </main>
    </div>
  );
}
