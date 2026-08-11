import { Badge } from "@/components/ui/Badge";
import type { Difficulty } from "@/lib/schemas";

const toneByDifficulty: Record<Difficulty, "success" | "warning" | "danger"> = {
  EASY: "success",
  MEDIUM: "warning",
  HARD: "danger",
};

export function DifficultyBadge({ difficulty }: { difficulty: Difficulty }) {
  return <Badge tone={toneByDifficulty[difficulty]}>{difficulty[0]}{difficulty.slice(1).toLowerCase()}</Badge>;
}
