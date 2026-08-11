# Backend — AI Coding Interview Platform

Spring Boot 3 / Java 21 modular monolith implementing Phase 2's vertical slice: **auth + profiles + problems + submissions (Judge0-backed code execution)**.

## What's implemented

- Signup / login / refresh / logout with JWT access tokens + rotating, hashed refresh tokens
- Role-based access control (`USER`, `RECRUITER`, `ADMIN`)
- User profile read/update
- Problem catalog: search (difficulty/tag/company), detail by slug, admin-only create
- Code execution: run against sample tests, submit against all tests, via a real Judge0 CE client (async submit + poll, 7 languages)
- Redis-backed rate limiting on submissions and AI requests
- **AI Coding Coach** (Gemini-backed): explain code, review code (correctness/edge cases/optimizations), time & space complexity analysis, edge case generation
- **AI Interview Mode**: adaptive text-based mock interviews (technical or behavioral) that generate a question, take an answer, generate a follow-up based on the full transcript, and produce AI-scored feedback (communication + technical scores) when ended
- Global error handling with a consistent `{ error: { code, message, details } }` envelope
- Flyway-managed schema (now includes interview tables)
- Unit tests (Mockito) for auth, problems, submissions, AI coach, and interview services
- A Testcontainers integration test exercising the real signup → login HTTP flow against real Postgres + Redis containers

## Not yet implemented (later phases)

Voice interviewer, resume analyzer, cover letter generator, contests, leaderboard, recruiter dashboard, admin panel UI, email sending, avatar/resume upload to Cloudinary, OAuth login. The AI module currently only calls Gemini; OpenRouter as a fallback provider is scaffolded in config (`app.ai.*`) but not wired to a second client yet.

## Prerequisites

- Java 21
- Maven 3.9+
- Docker (for Postgres/Redis/Judge0 locally, and for running the integration test)

## Running locally

```bash
cp .env.example .env   # fill in values, or just use the defaults below for local dev
docker compose up -d postgres redis judge0-db judge0-redis judge0-server judge0-worker
mvn spring-boot:run
```

The API comes up on `http://localhost:8080`. Swagger UI: `http://localhost:8080/swagger-ui.html`.

Alternatively, `docker compose up` brings up everything including the backend itself (built from the included `Dockerfile`).

## Running tests

```bash
# Unit tests only (no Docker needed)
mvn test -Dtest='!**/*IntegrationTest'

# Integration tests (needs Docker running — spins up real Postgres + Redis containers)
mvn test -Dtest='**/*IntegrationTest'

# Everything
mvn test
```

## Important honesty note

This project was generated in a sandboxed environment without internet access, so **`mvn compile` could not actually be executed against real Maven Central to verify a clean build**. The code was written carefully and reviewed for consistency (matching method signatures, entity/DTO field alignment, correct imports), but you should run `mvn clean verify` yourself as the first step before relying on this — and treat any compiler errors that turn up as expected friction to fix, not a sign the whole approach is wrong.

## API overview

| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/api/v1/auth/signup` | none | Create account |
| POST | `/api/v1/auth/login` | none | Get token pair |
| POST | `/api/v1/auth/refresh` | none | Rotate refresh token |
| POST | `/api/v1/auth/logout` | none | Revoke refresh token |
| GET | `/api/v1/users/me/profile` | user | Get own profile |
| PATCH | `/api/v1/users/me/profile` | user | Update own profile |
| GET | `/api/v1/problems` | none | Search problems |
| GET | `/api/v1/problems/{slug}` | none | Problem detail |
| POST | `/api/v1/problems` | admin | Create problem |
| POST | `/api/v1/problems/{slug}/submissions/run` | user | Run against sample tests |
| POST | `/api/v1/problems/{slug}/submissions` | user | Submit against all tests |
| GET | `/api/v1/problems/{slug}/submissions` | user | Submission history |
| POST | `/api/v1/ai/coach/explain` | user | Explain what code does |
| POST | `/api/v1/ai/coach/review` | user | Review code (correctness/edge cases/optimizations) |
| POST | `/api/v1/ai/coach/complexity` | user | Time & space complexity analysis |
| POST | `/api/v1/ai/coach/edge-cases` | user | Generate relevant edge cases |
| POST | `/api/v1/interviews` | user | Start an interview session, get opening question |
| GET | `/api/v1/interviews/{id}` | user | Get session transcript |
| POST | `/api/v1/interviews/{id}/answers` | user | Submit an answer, get the next question |
| POST | `/api/v1/interviews/{id}/end` | user | End early, get AI-scored feedback |

Full interactive docs at `/swagger-ui.html` once the app is running.
