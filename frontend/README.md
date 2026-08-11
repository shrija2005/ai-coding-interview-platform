# Frontend — AI Coding Interview Platform

Next.js 14 (App Router) + TypeScript + Tailwind, wired against the Phase 2 backend.

## What's implemented

- Landing page
- Signup / login (react-hook-form + zod, matching backend validation rules)
- JWT session in Zustand (persisted), with silent refresh-on-401 baked into the API client
- Problem list with difficulty filter
- Coding arena: Monaco editor, language switcher, Run (sample tests) / Submit (all tests), result panel with status/runtime/memory/stderr
- **AI Coach panel** in the arena: explain code, review code, complexity analysis, edge case generation — tabbed panel wired to the Gemini-backed backend endpoints
- **AI Interview page** (`/interview`): pick technical or behavioral, chat-style Q&A with an adaptive AI interviewer, ends with AI-scored feedback (communication + technical)
- Dashboard shell (auth-gated; stats are placeholders until the performance-dashboard feature exists)
- Unit tests (Vitest + Testing Library) for schemas and a UI primitive
- Playwright e2e smoke tests for the landing and signup pages

## Design direction

Dark, developer-tool aesthetic (the brief asked for Apple/Linear/Vercel-inspired, glassmorphism, dark mode) built around one signature motif tied to the product itself: a thin colored "diff gutter" rule (`.gutter-rule` in `globals.css`) borrowed from code-diff UIs, reused consistently across cards, callouts, and results instead of decorative flourishes. Typography pairs Inter (UI) with JetBrains Mono (code, stats, labels) — a deliberate choice since this product's whole subject is code. Accent color is electric indigo (`#6C5CE7`), with teal/coral/amber reserved strictly for accepted/failed/warning states so color always carries meaning.

## Prerequisites

- Node.js 20+
- The Phase 2 backend running (see `../backend/README.md`), or `NEXT_PUBLIC_API_BASE_URL` pointed at a deployed instance

## Running locally

```bash
cp .env.example .env.local
npm install
npm run dev
```

Visit `http://localhost:3000`.

## Testing

```bash
npm test          # Vitest unit tests
npm run test:e2e  # Playwright e2e (starts the dev server itself)
```

## Important honesty note

Like the backend, this was written in a sandboxed environment with no network access, so `npm install` / `npm run build` could not be run here to verify a clean build. Package versions were chosen to be mutually compatible as of early 2026 knowledge, and the code was reviewed for consistent imports and prop types, but you should run `npm install && npm run build` yourself as the first real check.

## Not yet implemented (later phases)

Mock-interview voice mode, contests/leaderboard, recruiter dashboard, admin panel, resume upload/analyzer, profile editing UI (the API exists; no page calls it yet), submission history view on the arena page (the hook exists; not yet rendered).
