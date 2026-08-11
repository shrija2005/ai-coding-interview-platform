"use client";

import { TopNav } from "@/components/layout/TopNav";
import { RequireAuth } from "@/components/layout/RequireAuth";
import { Card } from "@/components/ui/Card";
import { useCurrentUser } from "@/hooks/useAuth";
import Link from "next/link";

export default function DashboardPage() {
  const { email } = useCurrentUser();

  return (
    <RequireAuth>
      <div className="min-h-screen bg-canvas">
        <TopNav />
        <main className="mx-auto max-w-5xl px-6 py-10">
          <h1 className="text-2xl font-semibold text-text-primary">Welcome back</h1>
          <p className="mt-1 text-sm text-text-muted">{email}</p>

          <div className="mt-8 grid gap-4 md:grid-cols-3">
            <Card className="gutter-rule p-5">
              <p className="text-xs uppercase tracking-wide text-text-faint">Problems solved</p>
              <p className="mt-2 text-3xl font-semibold text-text-primary">—</p>
              <p className="mt-1 text-xs text-text-muted">Tracked once submission history ships here</p>
            </Card>
            <Card className="gutter-rule p-5">
              <p className="text-xs uppercase tracking-wide text-text-faint">Acceptance rate</p>
              <p className="mt-2 text-3xl font-semibold text-text-primary">—</p>
              <p className="mt-1 text-xs text-text-muted">Coming with the performance dashboard</p>
            </Card>
            <Card className="gutter-rule p-5">
              <p className="text-xs uppercase tracking-wide text-text-faint">Current streak</p>
              <p className="mt-2 text-3xl font-semibold text-text-primary">—</p>
              <p className="mt-1 text-xs text-text-muted">Coming with the performance dashboard</p>
            </Card>
          </div>

          <div className="mt-10 flex items-center gap-6">
            <Link href="/problems" className="text-sm text-accent hover:text-accent-hover">
              Browse problems &rarr;
            </Link>
            <Link href="/interview" className="text-sm text-accent hover:text-accent-hover">
              Start a mock interview &rarr;
            </Link>
          </div>
        </main>
      </div>
    </RequireAuth>
  );
}
