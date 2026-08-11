# Production checklist

Checked = actually implemented and reviewed. Unchecked = not done. This list is deliberately honest rather than aspirational — treat every unchecked box as real work remaining, not a formality.

## Security
- [x] Passwords hashed with BCrypt (cost 12)
- [x] JWT access tokens, short-lived (15 min default)
- [x] Refresh tokens rotated on use, hashed at rest (HMAC-SHA256), revocable
- [x] Role-based access control on admin endpoints
- [x] Input validation (Bean Validation server-side, Zod client-side)
- [x] Consistent error envelope that doesn't leak stack traces
- [x] Rate limiting on submissions and AI requests (Redis-backed)
- [x] CORS restricted to configured origins
- [ ] CSRF protection — not applicable as-is (stateless JWT API, no cookies), but revisit if refresh tokens ever move to httpOnly cookies
- [ ] Security headers (CSP, HSTS, X-Frame-Options) — not configured on the API responses yet
- [ ] Dependency vulnerability scanning (e.g. `mvn dependency-check`, `npm audit` in CI) — not wired into CI yet
- [ ] Secrets management beyond env vars (e.g. a real secrets manager) — fine for a portfolio project, not fine for real production

## Reliability
- [x] Judge0 client has timeout/retry via polling with max attempts
- [x] Graceful "AI not configured" / "AI unavailable" errors instead of 500s
- [ ] No circuit breaker / bulkhead around external calls (Judge0, Gemini) — a slow provider currently just makes requests slow, not fail fast
- [ ] No structured logging / correlation IDs across requests
- [ ] No APM or error tracking (Sentry, etc.) wired in
- [ ] Database connection pool sized for a single small instance (5 max) — fine for demo traffic, not load-tested beyond that

## Testing
- [x] Unit tests for auth, problems, submissions, AI coach, interview services (backend)
- [x] One Testcontainers integration test (signup/login flow against real Postgres + Redis)
- [x] Unit tests for schemas and one UI component (frontend)
- [x] Playwright e2e smoke test (landing + signup validation)
- [ ] No integration test coverage for problems/submissions/AI/interview endpoints yet — only auth
- [ ] No frontend integration tests against a running backend
- [ ] No load testing
- [ ] **Nothing in this repo has been compiled or run** — see the honesty notes in `backend/README.md` and `frontend/README.md`. This is the single most important unchecked box.

## Deployment
- [x] Dockerfiles for backend and frontend-compatible build
- [x] docker-compose for local dev (Postgres, Redis, Judge0, backend)
- [x] GitHub Actions CI workflow for backend (compile, test, package)
- [ ] No CI workflow for frontend yet
- [ ] Never actually deployed to Render/Netlify/Neon/Upstash — deployment guide is written but unexecuted
- [ ] No staging environment, only "local" and "hypothetical production"

## Product completeness (against the original feature list)
- [x] Auth (signup/login/refresh/logout — no email verification send, no OAuth)
- [x] Profile read/update (no avatar/resume upload)
- [x] Problem catalog + admin create (no bulk import, no problem editing/deleting)
- [x] Code execution (run/submit, 7 languages, history)
- [x] AI coach (explain/review/complexity/edge cases)
- [x] AI interview mode (adaptive Q&A, scored feedback) — text only, no voice
- [ ] Contests, leaderboard, ratings, badges
- [ ] Recruiter dashboard
- [ ] Admin panel UI (backend RBAC exists; no admin frontend)
- [ ] AI resume analyzer, AI cover letter generator
- [ ] Email sending, OAuth login, avatar/resume upload

## Bottom line

This is a real, coherent MVP slice — not a mockup — covering roughly a third of the original feature list, built with production patterns (proper auth, validation, error handling, rate limiting, tests) rather than shortcuts. It is not a finished product, and nothing in it has been verified to actually compile in a networked environment. Both of those things are true at once.
