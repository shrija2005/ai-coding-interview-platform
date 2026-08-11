# Deployment guide (free tier)

Every service below has a permanent free tier as of early 2026. Costs can appear if you exceed free-tier limits (e.g. Neon's compute hours, Render's free instance spin-down) -- check current pricing pages before relying on this for production traffic.

## 1. Database — Neon Postgres

1. Create a project at neon.tech (free tier: 0.5 GB storage, autosuspend after inactivity).
2. Copy the connection string. Set `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` from it (Neon's URL embeds credentials — split them, or use the JDBC-formatted URL Neon provides directly).
3. Flyway runs migrations automatically on backend startup — no manual schema setup needed.

## 2. Cache/rate-limiting — Upstash Redis

1. Create a free Redis database at upstash.com (free tier: 10,000 commands/day, 256MB).
2. Copy host, port, and password. Set `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`, and `REDIS_SSL=true`.

## 3. Code execution — Judge0 CE

Two options:

**Option A — self-host on a free VM** (recommended for control over quotas): deploy the `docker-compose.yml` Judge0 services (`judge0-db`, `judge0-redis`, `judge0-server`, `judge0-worker`) to any free-tier VM that allows Docker with `privileged` containers (Judge0 needs this for sandboxing). Fly.io and Oracle Cloud's free tier both work; Render's free web services do not support privileged containers, so Judge0 itself can't run there.

**Option B — RapidAPI's hosted Judge0** free tier (50 requests/day, good for demos only): sign up at rapidapi.com/judge0-official/api/judge0-ce, set `JUDGE0_BASE_URL=https://judge0-ce.p.rapidapi.com` and `JUDGE0_API_KEY` to your RapidAPI key.

## 4. Backend — Render

1. Push the `backend/` directory to a GitHub repo (or the monorepo root, pointing Render's root directory setting at `backend/`).
2. Create a new Web Service on render.com, connect the repo, set:
   - Build command: `mvn clean package -DskipTests`
   - Start command: `java -jar target/*.jar`
   - Or just point Render at the included `Dockerfile` (simpler, and matches what's tested locally).
3. Add all variables from `.env.example` in Render's environment settings.
4. Free tier spins down after 15 minutes idle — first request after idle takes ~30-60s to wake up. Fine for a portfolio project; mention it in your README/demo so reviewers aren't confused by the cold start.

## 5. Frontend — Netlify

1. Push `frontend/` to the repo (or point Netlify's base directory at `frontend/` in a monorepo).
2. Connect the repo at netlify.com. Build command: `npm run build`. Netlify auto-detects Next.js and handles SSR via their Next.js runtime plugin.
3. Set `NEXT_PUBLIC_API_BASE_URL` to your Render backend's public URL.
4. Custom domains and HTTPS are free and automatic on Netlify.

## 6. AI — Gemini free tier

1. Get a free API key at aistudio.google.com (free tier: 15 requests/minute on `gemini-1.5-flash` as of writing -- verify current limits, they change).
2. Set `GEMINI_API_KEY`. No other setup needed; the backend's `app.ai.requests-per-minute` config (default 5/user/minute) keeps you comfortably under the provider's global limit even with multiple users.

## 7. Post-deploy smoke test

Run through the Postman collection (`docs/postman-collection.json`) against your deployed `base_url` in this order: Signup → Get profile → Create problem (you'll need to manually promote your user to `ADMIN` via a direct SQL update the first time, since there's no admin UI yet) → Search problems → Run submission → AI explain → Start interview → Submit answer → End interview. If all of those return 2xx, the deployment is wired correctly end to end.

## Known gaps for a real production deploy

- No email sending yet (Resend is scaffolded in the original plan but not implemented), so email verification tokens are generated but never sent — signup works, but there's no verification flow to complete.
- No OAuth — email/password only.
- CORS is configured for a single origin (`CORS_ALLOWED_ORIGINS`); add your Netlify domain there.
- Render's free-tier cold start plus Judge0's own queue latency means a first code run after idle can take 10-20+ seconds — acceptable for a demo, worth noting to anyone testing it live.
