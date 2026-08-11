"use client";

import { TopNav } from "@/components/layout/TopNav";
import { RequireAuth } from "@/components/layout/RequireAuth";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { Badge } from "@/components/ui/Badge";
import { useEndInterview, useInterviewSession, useStartInterview, useSubmitInterviewAnswer } from "@/hooks/useInterview";
import type { InterviewMode } from "@/lib/schemas";
import { ApiError } from "@/lib/api-client";
import { useState } from "react";
import { Send, Square } from "lucide-react";

function ModeSelect({ onStart, isLoading }: { onStart: (mode: InterviewMode) => void; isLoading: boolean }) {
  return (
    <div className="mx-auto max-w-md py-20 text-center">
      <h1 className="text-2xl font-semibold text-text-primary">Start a mock interview</h1>
      <p className="mt-2 text-sm text-text-muted">
        Your AI interviewer asks one question at a time and adapts to your answers.
      </p>
      <div className="mt-8 flex justify-center gap-3">
        <Button size="lg" onClick={() => onStart("TECHNICAL")} isLoading={isLoading}>
          Technical
        </Button>
        <Button size="lg" variant="secondary" onClick={() => onStart("BEHAVIORAL")} isLoading={isLoading}>
          Behavioral
        </Button>
      </div>
    </div>
  );
}

export default function InterviewPage() {
  const [sessionId, setSessionId] = useState<string | null>(null);
  const [answer, setAnswer] = useState("");

  const startInterview = useStartInterview();
  const { data: session } = useInterviewSession(sessionId);
  const submitAnswer = useSubmitInterviewAnswer();
  const endInterview = useEndInterview();

  const handleStart = (mode: InterviewMode) => {
    startInterview.mutate(mode, { onSuccess: (data) => setSessionId(data.id) });
  };

  const handleSubmit = () => {
    if (!sessionId || !answer.trim()) return;
    submitAnswer.mutate({ id: sessionId, answer }, { onSuccess: () => setAnswer("") });
  };

  const handleEnd = () => {
    if (!sessionId) return;
    endInterview.mutate(sessionId);
  };

  return (
    <RequireAuth>
      <div className="flex h-screen flex-col bg-canvas">
        <TopNav />

        {!sessionId || !session ? (
          <ModeSelect onStart={handleStart} isLoading={startInterview.isPending} />
        ) : (
          <div className="mx-auto flex w-full max-w-2xl flex-1 flex-col overflow-hidden px-6 py-6">
            <div className="mb-4 flex items-center justify-between">
              <Badge tone="accent">{session.mode === "TECHNICAL" ? "Technical" : "Behavioral"} interview</Badge>
              {session.status === "IN_PROGRESS" && (
                <Button size="sm" variant="ghost" onClick={handleEnd} isLoading={endInterview.isPending}>
                  <Square className="h-3.5 w-3.5" /> End interview
                </Button>
              )}
            </div>

            <div className="flex-1 space-y-4 overflow-auto pr-1">
              {session.turns.map((turn, i) => (
                <div key={i} className={turn.role === "INTERVIEWER" ? "" : "flex justify-end"}>
                  <Card
                    className={
                      turn.role === "INTERVIEWER"
                        ? "gutter-rule max-w-lg p-4 text-sm"
                        : "max-w-lg border-accent/30 bg-accent/5 p-4 text-sm"
                    }
                  >
                    <p className="mb-1 font-mono text-[10px] uppercase tracking-wide text-text-faint">
                      {turn.role === "INTERVIEWER" ? "Interviewer" : "You"}
                    </p>
                    <p className="whitespace-pre-wrap text-text-primary">{turn.content}</p>
                  </Card>
                </div>
              ))}

              {session.status === "COMPLETED" && (
                <Card className="gutter-rule p-5">
                  <div className="mb-3 flex gap-4">
                    <div>
                      <p className="text-xs uppercase tracking-wide text-text-faint">Communication</p>
                      <p className="text-2xl font-semibold text-text-primary">{session.communicationScore ?? "—"}/10</p>
                    </div>
                    <div>
                      <p className="text-xs uppercase tracking-wide text-text-faint">Technical</p>
                      <p className="text-2xl font-semibold text-text-primary">{session.technicalScore ?? "—"}/10</p>
                    </div>
                  </div>
                  <p className="whitespace-pre-wrap text-sm text-text-muted">{session.feedback}</p>
                </Card>
              )}
            </div>

            {session.status === "IN_PROGRESS" && (
              <div className="mt-4 flex gap-2">
                <textarea
                  value={answer}
                  onChange={(e) => setAnswer(e.target.value)}
                  onKeyDown={(e) => {
                    if (e.key === "Enter" && !e.shiftKey) {
                      e.preventDefault();
                      handleSubmit();
                    }
                  }}
                  placeholder="Type your answer..."
                  rows={2}
                  className="flex-1 resize-none rounded-lg border border-border-subtle bg-surface px-3 py-2 text-sm text-text-primary placeholder:text-text-faint focus:border-accent focus:outline-none focus:ring-1 focus:ring-accent"
                />
                <Button onClick={handleSubmit} isLoading={submitAnswer.isPending}>
                  <Send className="h-4 w-4" />
                </Button>
              </div>
            )}

            {submitAnswer.isError && submitAnswer.error instanceof ApiError && (
              <p className="mt-2 text-xs text-danger">{submitAnswer.error.message}</p>
            )}
          </div>
        )}
      </div>
    </RequireAuth>
  );
}
