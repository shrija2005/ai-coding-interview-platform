# AI Coding Interview Platform

Master coding interviews with your personal AI interviewer.

A LeetCode/HackerRank-style coding practice platform enhanced with an AI coach and an AI-driven mock interviewer, built as a portfolio-grade full-stack project on free-tier infrastructure.

## What this actually is right now

A working MVP slice, not the full product described in the original brief. You can sign up, browse a problem catalog, write and run/submit code against a real Judge0 judge in 7 languages, get AI code review/explanations/complexity analysis, and do an adaptive AI-driven mock interview with scored feedback at the end.

Not built yet: contests/leaderboard, recruiter dashboard, admin UI, resume analyzer, cover letter generator, OAuth, email sending, avatar upload. See `docs/production-checklist.md` for the full honest breakdown.

**Nothing in this repo has been compiled or run** — it was built in a sandboxed environment without internet/package-registry access. Run `mvn clean verify` (backend) and `npm install && npm run build` (frontend) as your first step. See each package's README for details.

## Repository layout

```
.
├── backend/          Spring Boot 3 / Java 21 API
├── frontend/          Next.js 14 / TypeScript web app
└── docs/
    ├── 01-architecture.md        Phase 1 system design
    ├── deployment-guide.md       Free-tier deploy steps (Render/Netlify/Neon/Upstash)
    ├── production-checklist.md   Honest status of security/reliability/testing/features
    └── postman-collection.json   Every implemented endpoint, ready to import
```

## Quick start (local)

```bash
# 1. Backend + its infra
cd backend
cp .env.example .env
docker compose up -d postgres redis judge0-db judge0-redis judge0-server judge0-worker
mvn spring-boot:run

# 2. Frontend, in a second terminal
cd frontend
cp .env.example .env.local
npm install
npm run dev
```

Visit `http://localhost:3000`. API docs at `http://localhost:8080/swagger-ui.html`.

AI features (`/api/v1/ai/coach/*`, `/api/v1/interviews/*`) need a free Gemini API key from aistudio.google.com set as `GEMINI_API_KEY` in `backend/.env` — without it they return a clear "AI not configured" error rather than failing silently.

## Tech stack

**Frontend**: Next.js 14 (App Router), TypeScript, Tailwind, React Query, Zustand, React Hook Form + Zod, Monaco Editor, Framer Motion, Lucide icons.

**Backend**: Java 21, Spring Boot 3, Spring Security (JWT), Spring Data JPA/Hibernate, PostgreSQL, Redis, Flyway, springdoc/Swagger.

**External services (all free tier)**: Neon (Postgres), Upstash (Redis), Judge0 CE (code execution), Google Gemini (AI), Netlify (frontend hosting), Render (backend hosting).

## Documentation index

- Architecture and module boundaries: `docs/01-architecture.md`
- Database schema: see the ER diagram generated alongside this project, or read the Flyway migrations directly in `backend/src/main/resources/db/migration/`
- API reference: Swagger UI when running, or `docs/postman-collection.json` for a ready-to-use collection
- Deployment: `docs/deployment-guide.md`
- What's really done vs not: `docs/production-checklist.md`
- Per-package details and honesty notes on build verification: `backend/README.md`, `frontend/README.md`

## License

Not yet chosen — add one (MIT is a reasonable default for a portfolio project) before publishing publicly.
