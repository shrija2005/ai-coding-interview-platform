import { TopNav } from "@/components/layout/TopNav";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import Link from "next/link";
import { ArrowRight, Bot, GitBranch, Timer } from "lucide-react";

export default function HomePage() {
  return (
    <div className="min-h-screen bg-canvas bg-grid-fade">
      <TopNav />

      <section className="mx-auto max-w-5xl px-6 pb-20 pt-24 text-center">
        <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-border-subtle bg-surface px-3 py-1 font-mono text-xs text-text-muted">
          <span className="h-1.5 w-1.5 rounded-full bg-success" />
          now interviewing 24/7
        </div>
        <h1 className="text-balance font-sans text-5xl font-semibold tracking-tight text-text-primary md:text-6xl">
          Master coding interviews with your{" "}
          <span className="text-accent">personal AI interviewer</span>
        </h1>
        <p className="mx-auto mt-6 max-w-2xl text-lg text-text-muted">
          Practice real interview problems, run your code against a real judge, and get
          honest feedback on your solution -- not just a green checkmark.
        </p>
        <div className="mt-10 flex items-center justify-center gap-3">
          <Link href="/signup">
            <Button size="lg">
              Start practicing <ArrowRight className="h-4 w-4" />
            </Button>
          </Link>
          <Link href="/problems">
            <Button size="lg" variant="secondary">
              Browse problems
            </Button>
          </Link>
        </div>
      </section>

      <section className="mx-auto grid max-w-5xl gap-4 px-6 pb-24 md:grid-cols-3">
        <Card className="gutter-rule p-6">
          <GitBranch className="mb-3 h-5 w-5 text-accent" />
          <h3 className="font-medium text-text-primary">Real execution, not mocks</h3>
          <p className="mt-2 text-sm text-text-muted">
            Every run and submission executes against a real judge across seven languages,
            with actual runtime and memory numbers.
          </p>
        </Card>
        <Card className="gutter-rule p-6">
          <Timer className="mb-3 h-5 w-5 text-warning" />
          <h3 className="font-medium text-text-primary">Company-tagged problems</h3>
          <p className="mt-2 text-sm text-text-muted">
            Filter by difficulty, topic, or the companies known to ask them, and track
            your history per problem.
          </p>
        </Card>
        <Card className="gutter-rule p-6">
          <Bot className="mb-3 h-5 w-5 text-success" />
          <h3 className="font-medium text-text-primary">AI coach, coming next</h3>
          <p className="mt-2 text-sm text-text-muted">
            Explanations, complexity analysis, and a full mock-interview mode are next up
            on the roadmap.
          </p>
        </Card>
      </section>
    </div>
  );
}
