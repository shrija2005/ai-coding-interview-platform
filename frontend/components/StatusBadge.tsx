import { Badge } from "@/components/ui/Badge";
import type { SubmissionStatus } from "@/lib/schemas";

const config: Record<SubmissionStatus, { label: string; tone: "success" | "danger" | "warning" | "neutral" | "accent" }> = {
  PENDING: { label: "Pending", tone: "neutral" },
  RUNNING: { label: "Running", tone: "accent" },
  ACCEPTED: { label: "Accepted", tone: "success" },
  WRONG_ANSWER: { label: "Wrong Answer", tone: "danger" },
  TIME_LIMIT_EXCEEDED: { label: "Time Limit Exceeded", tone: "warning" },
  MEMORY_LIMIT_EXCEEDED: { label: "Memory Limit Exceeded", tone: "warning" },
  RUNTIME_ERROR: { label: "Runtime Error", tone: "danger" },
  COMPILE_ERROR: { label: "Compile Error", tone: "danger" },
  INTERNAL_ERROR: { label: "Internal Error", tone: "danger" },
};

export function StatusBadge({ status }: { status: SubmissionStatus }) {
  const { label, tone } = config[status];
  return <Badge tone={tone}>{label}</Badge>;
}
