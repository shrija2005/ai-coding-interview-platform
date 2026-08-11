"use client";

import { useIsAuthenticated, useLogout } from "@/hooks/useAuth";
import { Button } from "@/components/ui/Button";
import Link from "next/link";
import { Code2 } from "lucide-react";

export function TopNav() {
  const isAuthenticated = useIsAuthenticated();
  const logout = useLogout();

  return (
    <header className="glass-panel sticky top-0 z-40 border-b">
      <div className="mx-auto flex h-14 max-w-7xl items-center justify-between px-6">
        <Link href="/" className="flex items-center gap-2 font-semibold tracking-tight">
          <Code2 className="h-5 w-5 text-accent" strokeWidth={2.25} />
          <span className="font-mono text-sm">interview.ai</span>
        </Link>

        <nav className="hidden items-center gap-6 text-sm text-text-muted md:flex">
          <Link href="/problems" className="hover:text-text-primary">Problems</Link>
          {isAuthenticated && (
            <>
              <Link href="/interview" className="hover:text-text-primary">AI Interview</Link>
              <Link href="/dashboard" className="hover:text-text-primary">Dashboard</Link>
            </>
          )}
        </nav>

        <div className="flex items-center gap-3">
          {isAuthenticated ? (
            <Button variant="ghost" size="sm" onClick={logout}>
              Log out
            </Button>
          ) : (
            <>
              <Link href="/login">
                <Button variant="ghost" size="sm">Log in</Button>
              </Link>
              <Link href="/signup">
                <Button size="sm">Sign up</Button>
              </Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
