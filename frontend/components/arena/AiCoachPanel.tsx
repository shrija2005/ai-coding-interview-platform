"use client";

import { Button } from "@/components/ui/Button";
import { useExplainCode, useExplainComplexity, useGenerateEdgeCases, useReviewCode } from "@/hooks/useAiCoach";
import { ApiError } from "@/lib/api-client";
import { cn } from "@/lib/utils";
import { Sparkles } from "lucide-react";
import { useState } from "react";

type Tab = "explain" | "review" | "complexity" | "edge-cases";

const tabs: { id: Tab; label: string }[] = [
  { id: "explain", label: "Explain" },
  { id: "review", label: "Review" },
  { id: "complexity", label: "Complexity" },
  { id: "edge-cases", label: "Edge Cases" },
];

interface AiCoachPanelProps {
  language: string;
  sourceCode: string;
  problemDescription?: string;
}

export function AiCoachPanel({ language, sourceCode, problemDescription }: AiCoachPanelProps) {
  const [activeTab, setActiveTab] = useState<Tab>("explain");

  const explain = useExplainCode();
  const review = useReviewCode();
  const complexity = useExplainComplexity();
  const edgeCases = useGenerateEdgeCases();

  const mutationByTab = { explain, review, complexity, "edge-cases": edgeCases } as const;
  const activeMutation = mutationByTab[activeTab];

  const handleRun = () => {
    if (!sourceCode.trim()) return;
    if (activeTab === "explain") explain.mutate({ language, sourceCode });
    if (activeTab === "complexity") complexity.mutate({ language, sourceCode });
    if (activeTab === "review") review.mutate({ language, sourceCode, problemDescription });
    if (activeTab === "edge-cases") edgeCases.mutate({ language, sourceCode, problemDescription });
  };

  return (
    <div className="flex h-full flex-col overflow-hidden">
      <div className="flex items-center justify-between border-b border-border-subtle px-3 py-2">
        <div className="flex gap-1">
          {tabs.map((tab) => (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={cn(
                "rounded-md px-2.5 py-1 text-xs font-medium transition-colors",
                activeTab === tab.id
                  ? "bg-accent/15 text-accent"
                  : "text-text-muted hover:text-text-primary"
              )}
            >
              {tab.label}
            </button>
          ))}
        </div>
        <Button size="sm" variant="secondary" onClick={handleRun} isLoading={activeMutation.isPending}>
          <Sparkles className="h-3.5 w-3.5" /> Ask AI
        </Button>
      </div>

      <div className="flex-1 overflow-auto p-4 text-sm">
        {activeMutation.isIdle && (
          <p className="text-text-faint">
            Write some code, then click &quot;Ask AI&quot; for {tabs.find((t) => t.id === activeTab)?.label.toLowerCase()}.
          </p>
        )}
        {activeMutation.isPending && (
          <div className="flex items-center gap-2 text-text-muted">
            <span className="h-2 w-2 animate-pulse rounded-full bg-accent" />
            Thinking...
          </div>
        )}
        {activeMutation.isError && (
          <p className="text-danger">
            {activeMutation.error instanceof ApiError
              ? activeMutation.error.message
              : "The AI coach is unavailable right now."}
          </p>
        )}
        {activeMutation.isSuccess && (
          <div className="whitespace-pre-wrap font-mono text-xs leading-relaxed text-text-primary">
            {activeMutation.data.content}
          </div>
        )}
      </div>
    </div>
  );
}
