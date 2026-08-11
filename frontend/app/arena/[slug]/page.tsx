"use client";

import { TopNav } from "@/components/layout/TopNav";
import { CodeEditor } from "@/components/arena/CodeEditor";
import { ResultPanel } from "@/components/arena/ResultPanel";
import { AiCoachPanel } from "@/components/arena/AiCoachPanel";
import { DifficultyBadge } from "@/components/DifficultyBadge";
import { Button } from "@/components/ui/Button";
import { useProblemDetail } from "@/hooks/useProblems";
import { useRunCode, useSubmitCode } from "@/hooks/useSubmission";
import { useIsAuthenticated } from "@/hooks/useAuth";
import type { SubmissionResult } from "@/lib/schemas";
import { useParams } from "next/navigation";
import { useState } from "react";
import Link from "next/link";
import { Play, Send } from "lucide-react";

const starterCode: Record<string, string> = {
  python: "def solve():\n    pass\n",
  javascript: "function solve() {\n\n}\n",
  typescript: "function solve(): void {\n\n}\n",
  java: "class Solution {\n    public void solve() {\n\n    }\n}\n",
  cpp: "#include <bits/stdc++.h>\nusing namespace std;\n\nint main() {\n\n    return 0;\n}\n",
  go: "package main\n\nfunc main() {\n\n}\n",
  rust: "fn main() {\n\n}\n",
};

export default function ArenaPage() {
  const params = useParams<{ slug: string }>();
  const slug = params.slug;
  const { data: problem, isLoading, isError } = useProblemDetail(slug);
  const isAuthenticated = useIsAuthenticated();

  const [language, setLanguage] = useState("python");
  const [code, setCode] = useState(starterCode.python ?? "");
  const [result, setResult] = useState<SubmissionResult | null>(null);
  const [bottomTab, setBottomTab] = useState<"results" | "ai-coach">("results");

  const runCode = useRunCode();
  const submitCode = useSubmitCode();

  const handleLanguageChange = (next: string) => {
    setLanguage(next);
    setCode(starterCode[next] ?? "");
  };

  const handleRun = () => {
    runCode.mutate(
      { slug, language, sourceCode: code },
      { onSuccess: (data) => setResult(data) }
    );
  };

  const handleSubmit = () => {
    submitCode.mutate(
      { slug, language, sourceCode: code },
      { onSuccess: (data) => setResult(data) }
    );
  };

  if (isLoading) {
    return (
      <div className="min-h-screen bg-canvas">
        <TopNav />
        <div className="p-10 text-sm text-text-muted">Loading problem...</div>
      </div>
    );
  }

  if (isError || !problem) {
    return (
      <div className="min-h-screen bg-canvas">
        <TopNav />
        <div className="p-10 text-sm text-danger">Couldn&apos;t find this problem.</div>
      </div>
    );
  }

  return (
    <div className="flex h-screen flex-col bg-canvas">
      <TopNav />
      <div className="grid flex-1 grid-cols-1 gap-4 overflow-hidden p-4 md:grid-cols-2">
        {/* Left: problem statement */}
        <div className="glass-panel overflow-auto rounded-xl p-6">
          <div className="mb-3 flex items-center gap-3">
            <h1 className="text-xl font-semibold text-text-primary">{problem.title}</h1>
            <DifficultyBadge difficulty={problem.difficulty} />
          </div>
          <div className="mb-4 flex gap-1.5">
            {problem.tags.map((tag) => (
              <span key={tag} className="rounded-full border border-border-subtle px-2 py-0.5 font-mono text-xs text-text-muted">
                {tag}
              </span>
            ))}
          </div>
          <p className="whitespace-pre-wrap text-sm leading-relaxed text-text-primary">{problem.description}</p>

          {problem.constraints && (
            <>
              <h3 className="mb-2 mt-6 text-sm font-medium text-text-muted">Constraints</h3>
              <pre className="whitespace-pre-wrap rounded-lg bg-surface-raised p-3 font-mono text-xs text-text-muted">
                {problem.constraints}
              </pre>
            </>
          )}

          {problem.sampleTestCases.length > 0 && (
            <>
              <h3 className="mb-2 mt-6 text-sm font-medium text-text-muted">Sample tests</h3>
              <div className="space-y-3">
                {problem.sampleTestCases.map((tc, i) => (
                  <div key={i} className="gutter-rule rounded-lg bg-surface-raised p-3 font-mono text-xs">
                    <p className="text-text-muted">Input: <span className="text-text-primary">{tc.input}</span></p>
                    <p className="mt-1 text-text-muted">Output: <span className="text-text-primary">{tc.expectedOutput}</span></p>
                  </div>
                ))}
              </div>
            </>
          )}
        </div>

        {/* Right: editor + results */}
        <div className="flex flex-col gap-4 overflow-hidden">
          <div className="min-h-0 flex-1">
            <CodeEditor language={language} onLanguageChange={handleLanguageChange} value={code} onChange={setCode} />
          </div>

          {!isAuthenticated ? (
            <div className="rounded-xl border border-border-subtle bg-surface p-4 text-sm text-text-muted">
              <Link href="/login" className="text-accent hover:text-accent-hover">Log in</Link> to run and submit code.
            </div>
          ) : (
            <div className="flex gap-2">
              <Button variant="secondary" onClick={handleRun} isLoading={runCode.isPending} className="flex-1">
                <Play className="h-4 w-4" /> Run
              </Button>
              <Button onClick={handleSubmit} isLoading={submitCode.isPending} className="flex-1">
                <Send className="h-4 w-4" /> Submit
              </Button>
            </div>
          )}

          <div className="h-56 shrink-0 rounded-xl border border-border-subtle bg-surface">
            <div className="flex items-center gap-1 border-b border-border-subtle px-2 py-1.5">
              <button
                onClick={() => setBottomTab("results")}
                className={`rounded-md px-2.5 py-1 text-xs font-medium transition-colors ${
                  bottomTab === "results" ? "bg-accent/15 text-accent" : "text-text-muted hover:text-text-primary"
                }`}
              >
                Results
              </button>
              <button
                onClick={() => setBottomTab("ai-coach")}
                className={`rounded-md px-2.5 py-1 text-xs font-medium transition-colors ${
                  bottomTab === "ai-coach" ? "bg-accent/15 text-accent" : "text-text-muted hover:text-text-primary"
                }`}
              >
                AI Coach
              </button>
            </div>
            <div className="h-[calc(100%-33px)]">
              {bottomTab === "results" ? (
                <ResultPanel result={result} isPending={runCode.isPending || submitCode.isPending} />
              ) : (
                <AiCoachPanel language={language} sourceCode={code} problemDescription={problem.description} />
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
