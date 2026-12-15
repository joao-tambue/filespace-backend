CREATE TABLE users (
    id            UUID PRIMARY KEY,
    name          VARCHAR(120) NOT NULL,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL
);

CREATE UNIQUE INDEX ux_users_email ON users (LOWER(email));

CREATE TABLE refresh_tokens (
    id          UUID PRIMARY KEY,
    user_id     UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash  VARCHAR(64) NOT NULL UNIQUE,
    expires_at  TIMESTAMPTZ NOT NULL,
    revoked_at  TIMESTAMPTZ,
    created_at  TIMESTAMPTZ NOT NULL
);

CREATE INDEX ix_refresh_tokens_user_id ON refresh_tokens (user_id);

CREATE TABLE stored_files (
    id                UUID PRIMARY KEY,
    owner_id          UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    original_name     VARCHAR(255) NOT NULL,
    storage_key       VARCHAR(512) NOT NULL UNIQUE,
    content_type      VARCHAR(100) NOT NULL,
    category          VARCHAR(20)  NOT NULL,
    size_bytes        BIGINT       NOT NULL,
    checksum_sha256   VARCHAR(64)  NOT NULL,
    created_at        TIMESTAMPTZ  NOT NULL
);

CREATE INDEX ix_stored_files_owner_created ON stored_files (owner_id, created_at DESC);
CREATE INDEX ix_stored_files_owner_category ON stored_files (owner_id, category, created_at DESC);
