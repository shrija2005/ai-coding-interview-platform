CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE users (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email             VARCHAR(255) NOT NULL UNIQUE,
    password_hash     VARCHAR(255),
    role              VARCHAR(20) NOT NULL DEFAULT 'USER',
    oauth_provider    VARCHAR(50),
    oauth_id          VARCHAR(255),
    email_verified    BOOLEAN NOT NULL DEFAULT FALSE,
    verification_token VARCHAR(255),
    reset_token       VARCHAR(255),
    reset_token_expires_at TIMESTAMPTZ,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_users_email ON users (email);

CREATE TABLE refresh_tokens (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash  VARCHAR(255) NOT NULL UNIQUE,
    expires_at  TIMESTAMPTZ NOT NULL,
    revoked     BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens (user_id);

CREATE TABLE profiles (
    user_id     UUID PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    display_name VARCHAR(100),
    bio         TEXT,
    avatar_url  VARCHAR(500),
    github_url  VARCHAR(255),
    linkedin_url VARCHAR(255),
    resume_url  VARCHAR(500),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE profile_skills (
    user_id UUID NOT NULL REFERENCES profiles (user_id) ON DELETE CASCADE,
    skill   VARCHAR(100) NOT NULL
);

CREATE INDEX idx_profile_skills_user_id ON profile_skills (user_id);

CREATE TABLE problems (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    slug         VARCHAR(150) NOT NULL UNIQUE,
    title        VARCHAR(200) NOT NULL,
    difficulty   VARCHAR(10) NOT NULL CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD')),
    description  TEXT NOT NULL,
    constraints  TEXT,
    tags         TEXT[] NOT NULL DEFAULT '{}',
    companies    TEXT[] NOT NULL DEFAULT '{}',
    time_limit_ms   INTEGER NOT NULL DEFAULT 2000,
    memory_limit_kb INTEGER NOT NULL DEFAULT 262144,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_problems_difficulty ON problems (difficulty);
CREATE INDEX idx_problems_tags ON problems USING GIN (tags);

CREATE TABLE test_cases (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    problem_id      UUID NOT NULL REFERENCES problems (id) ON DELETE CASCADE,
    input           TEXT NOT NULL,
    expected_output TEXT NOT NULL,
    is_sample       BOOLEAN NOT NULL DEFAULT FALSE,
    display_order   INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX idx_test_cases_problem_id ON test_cases (problem_id);

CREATE TABLE submissions (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    problem_id    UUID NOT NULL REFERENCES problems (id) ON DELETE CASCADE,
    language      VARCHAR(30) NOT NULL,
    source_code   TEXT NOT NULL,
    status        VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    is_submit     BOOLEAN NOT NULL DEFAULT FALSE,
    runtime_ms    INTEGER,
    memory_kb     INTEGER,
    passed_tests  INTEGER NOT NULL DEFAULT 0,
    total_tests   INTEGER NOT NULL DEFAULT 0,
    stderr        TEXT,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_submissions_user_id ON submissions (user_id);
CREATE INDEX idx_submissions_problem_id ON submissions (problem_id);
CREATE INDEX idx_submissions_user_problem ON submissions (user_id, problem_id);
