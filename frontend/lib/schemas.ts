import { z } from "zod";

export const signupSchema = z.object({
  email: z.string().email("Enter a valid email address"),
  password: z.string().min(8, "Password must be at least 8 characters"),
  displayName: z.string().min(1, "Enter your name").max(100),
});
export type SignupInput = z.infer<typeof signupSchema>;

export const loginSchema = z.object({
  email: z.string().email("Enter a valid email address"),
  password: z.string().min(1, "Enter your password"),
});
export type LoginInput = z.infer<typeof loginSchema>;

export const difficulties = ["EASY", "MEDIUM", "HARD"] as const;
export type Difficulty = (typeof difficulties)[number];

export interface ProblemSummary {
  id: string;
  slug: string;
  title: string;
  difficulty: Difficulty;
  tags: string[];
  companies: string[];
}

export interface ProblemDetail {
  id: string;
  slug: string;
  title: string;
  difficulty: Difficulty;
  description: string;
  constraints: string | null;
  tags: string[];
  companies: string[];
  timeLimitMs: number;
  memoryLimitKb: number;
  sampleTestCases: { input: string; expectedOutput: string }[];
}

export type SubmissionStatus =
  | "PENDING"
  | "RUNNING"
  | "ACCEPTED"
  | "WRONG_ANSWER"
  | "TIME_LIMIT_EXCEEDED"
  | "MEMORY_LIMIT_EXCEEDED"
  | "RUNTIME_ERROR"
  | "COMPILE_ERROR"
  | "INTERNAL_ERROR";

export interface SubmissionResult {
  id: string;
  language: string;
  status: SubmissionStatus;
  isSubmit: boolean;
  runtimeMs: number | null;
  memoryKb: number | null;
  passedTests: number;
  totalTests: number;
  stderr: string | null;
  createdAt: string;
}

export interface PageResponse<T> {
  data: T[];
  meta: { page: number; size: number; totalElements: number; totalPages: number };
}

export const supportedLanguages = [
  { id: "python", label: "Python", monacoId: "python" },
  { id: "javascript", label: "JavaScript", monacoId: "javascript" },
  { id: "typescript", label: "TypeScript", monacoId: "typescript" },
  { id: "java", label: "Java", monacoId: "java" },
  { id: "cpp", label: "C++", monacoId: "cpp" },
  { id: "go", label: "Go", monacoId: "go" },
  { id: "rust", label: "Rust", monacoId: "rust" },
] as const;

// --- AI Coach ---

export interface AiTextResponse {
  content: string;
}

// --- AI Interview ---

export type InterviewMode = "TECHNICAL" | "BEHAVIORAL";
export type InterviewStatus = "IN_PROGRESS" | "COMPLETED" | "ABANDONED";
export type TurnRole = "INTERVIEWER" | "CANDIDATE";

export interface InterviewTurn {
  role: TurnRole;
  content: string;
  createdAt: string;
}

export interface InterviewSession {
  id: string;
  mode: InterviewMode;
  status: InterviewStatus;
  turns: InterviewTurn[];
  feedback: string | null;
  communicationScore: number | null;
  technicalScore: number | null;
}
