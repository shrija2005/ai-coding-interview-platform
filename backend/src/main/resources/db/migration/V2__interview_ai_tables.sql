CREATE TABLE interview_sessions (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id               UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    mode                  VARCHAR(20) NOT NULL CHECK (mode IN ('TECHNICAL', 'BEHAVIORAL')),
    status                VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS'
                              CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'ABANDONED')),
    feedback              TEXT,
    communication_score   INTEGER CHECK (communication_score BETWEEN 1 AND 10),
    technical_score       INTEGER CHECK (technical_score BETWEEN 1 AND 10),
    started_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    ended_at              TIMESTAMPTZ
);

CREATE INDEX idx_interview_sessions_user_id ON interview_sessions (user_id);

CREATE TABLE interview_turns (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id  UUID NOT NULL REFERENCES interview_sessions (id) ON DELETE CASCADE,
    role        VARCHAR(20) NOT NULL CHECK (role IN ('INTERVIEWER', 'CANDIDATE')),
    content     TEXT NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_interview_turns_session_id ON interview_turns (session_id);
