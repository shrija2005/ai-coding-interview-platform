# AI Coding Interview Platform — Phase 1: Architecture

## 1. Scope of this phase

This document locks the decisions everything else builds on: system architecture, service boundaries, data model, folder structure, and API conventions. Phases 2–7 (backend, frontend, AI features, testing, deployment, docs) will be built against this foundation in later passes, incrementally, so each phase actually compiles and runs before the next begins.

A note on scope honesty: the original spec lists 40+ feature areas (contests, recruiter dashboard, voice AI interviewer, admin panel, resume ATS scoring, etc.). That's a real multi-month product. Treat what follows as the architecture for the *full* vision, but plan to implement it in vertical slices — e.g. "auth + one coding arena problem end-to-end" before "contests + leaderboard" — rather than all surfaces at once. That's the only way to keep the "no placeholders, everything works" requirement true.

## 2. High-level system architecture

- **Client**: Next.js 14 (App Router) + TypeScript, deployed to Netlify (static/SSR via Netlify's Next runtime).
- **API**: Spring Boot 3 / Java 21 modular monolith (not microservices — microservices would blow the "free tier" hosting budget and add operational complexity with no benefit at this scale), deployed to Render.
- **Database**: PostgreSQL (Neon, serverless free tier) via Spring Data JPA / Hibernate.
- **Cache/session/rate-limit store**: Redis (Upstash free tier).
- **Code execution**: Judge0 CE, either self-hosted via Docker (RapidAPI free tier is rate-limited) — recommended: self-host Judge0 on a Render free worker or a separate free VM.
- **AI**: Google Gemini free tier + OpenRouter free models, called from a dedicated `ai` module in the backend (never directly from the frontend, to protect API keys and allow response caching).
- **File storage**: Cloudinary free tier (avatars, resumes).
- **Email**: Resend free tier (verification, password reset).
- **Monitoring**: Prometheus + Grafana OSS (self-hosted via Docker Compose, optional in prod given free-tier hosting constraints — documented as "run locally / on your own box" rather than promised as hosted infra).

Why a modular monolith and not microservices: a single Spring Boot deployable with clean internal module boundaries (`auth`, `problems`, `submissions`, `ai`, `interviews`, `contests`, `users`, `admin`) gives you the same separation-of-concerns and testability as microservices, without needing a service mesh, multiple free-tier dynos, or distributed tracing — all of which are hard to justify on free hosting. If a module ever needs to scale independently, it's already isolated enough to extract later.

## 3. Request flow (high level)

Browser → Next.js (Netlify) → Spring Boot API (Render) → {Postgres, Redis, Judge0, Gemini/OpenRouter, Cloudinary, Resend}.

The frontend never calls Judge0, the AI providers, Cloudinary, or Resend directly — everything routes through the backend so secrets stay server-side and so AI/code-execution calls can be rate-limited and cached in Redis.

## 4. Backend module map (Spring Boot, single deployable)

```
com.aiinterview.platform
├── auth/            signup, login, refresh, oauth, password reset, email verification
├── users/            profile, skills, projects, resume metadata
├── problems/          problem CRUD, tags, companies, difficulty
├── submissions/       run/submit code, Judge0 client, execution history
├── ai/                 gemini + openrouter clients, coach, interviewer, resume analyzer
├── interviews/        interview sessions, question flow, transcripts, scoring
├── contests/           contest scheduling, leaderboard, rating
├── recruiter/          candidate views, reports (post-MVP slice)
├── admin/              user/question/tag management, analytics
├── common/            exceptions, validation, pagination, security config, logging
└── config/             DataSource, Redis, CORS, OpenAPI/Swagger, rate limiting
```

Each module follows: `controller -> service -> repository (Spring Data JPA)` with DTOs at the controller boundary (never expose JPA entities directly), and module-local exceptions mapped by a global `@ControllerAdvice`.

## 5. Core database schema (Phase 1 subset)

Full DDL and Flyway/Liquibase migrations come in Phase 2. At the architecture stage, the entities that matter are:

- `users` (id, email, password_hash, role, oauth_provider, email_verified, created_at)
- `profiles` (user_id FK, bio, avatar_url, github, linkedin, resume_url)
- `problems` (id, title, difficulty, tags[], company[], description, constraints)
- `test_cases` (id, problem_id FK, input, expected_output, is_sample)
- `submissions` (id, user_id FK, problem_id FK, language, code, status, runtime_ms, memory_kb, created_at)
- `interview_sessions` (id, user_id FK, mode, status, started_at, ended_at)
- `interview_turns` (id, session_id FK, role, content, created_at)
- `contests` (id, title, start_at, end_at)
- `contest_entries` (id, contest_id FK, user_id FK, rating_delta, rank)

Relationships: one user → many submissions, one user → many interview_sessions, one problem → many test_cases and many submissions, one contest → many contest_entries.

## 6. Frontend structure (Next.js App Router)

```
apps/web
├── app/
│   ├── (auth)/          login, signup, forgot-password
│   ├── (dashboard)/     dashboard, profile, performance
│   ├── arena/[slug]/    Monaco editor + problem view
│   ├── interview/       AI interview mode
│   ├── contests/        contest list + live contest
│   └── admin/           admin panel (role-gated)
├── components/          reusable UI (shadcn-based)
├── hooks/                custom hooks (useAuth, useSubmission, ...)
├── lib/                   api client, zod schemas, utils
├── store/                zustand stores
└── styles/
```

## 7. API conventions

- REST, versioned under `/api/v1`.
- Auth: short-lived JWT access token (15 min) + httpOnly refresh token cookie (7 days).
- All mutating endpoints validated with Bean Validation server-side and Zod client-side (same rules mirrored, not just client-side trust).
- Pagination: `?page=&size=&sort=`, consistent envelope `{ data, meta }`.
- Errors: consistent envelope `{ error: { code, message, details } }`, mapped from a shared exception hierarchy.
- Documented via springdoc-openapi → Swagger UI at `/swagger-ui.html`.

## 8. What Phase 2 will deliver

A compiling, runnable Spring Boot project implementing `auth` + `users` + `problems` + `submissions` end-to-end against Postgres, with Judge0 wired for run/submit, Flyway migrations, and passing unit/integration tests for that slice — before AI features, contests, or admin are touched.

