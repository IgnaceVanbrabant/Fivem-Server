-- ============================================================================
-- Horizon Roleplay — baseline schema (hand-authored, applied by Flyway as V1)
-- ----------------------------------------------------------------------------
-- This file is the single source of truth for the database schema.
-- Hibernate is configured with ddl-auto: validate and NEVER generates DDL.
-- A copy is kept at the repository root as schema.sql for easy review;
-- `make sync-schema` (see backend/README.md) keeps the two in sync.
-- ============================================================================

-- ---------------------------------------------------------------------------
-- users
-- ---------------------------------------------------------------------------
CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(32)  NOT NULL,
    email           VARCHAR(255) NOT NULL,
    -- BCrypt output is 60 chars; leave headroom for future algorithms.
    password_hash   VARCHAR(100) NOT NULL,
    fivem_id        VARCHAR(64),
    discord_id      VARCHAR(64),
    -- Account lockout bookkeeping (brute-force protection).
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until    TIMESTAMPTZ,
    enabled         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email    UNIQUE (email),
    CONSTRAINT ck_users_username_format CHECK (username ~ '^[A-Za-z0-9_]{3,32}$')
);

-- ---------------------------------------------------------------------------
-- roles / user_roles  (ROLE_USER, ROLE_STAFF, ROLE_ADMIN)
-- ---------------------------------------------------------------------------
CREATE TABLE roles (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_roles_name UNIQUE (name),
    CONSTRAINT ck_roles_name CHECK (name IN ('ROLE_USER', 'ROLE_STAFF', 'ROLE_ADMIN'))
);

CREATE TABLE user_roles (
    user_id    BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role_id    BIGINT NOT NULL REFERENCES roles (id) ON DELETE RESTRICT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, role_id)
);

CREATE INDEX idx_user_roles_role_id ON user_roles (role_id);

INSERT INTO roles (name) VALUES ('ROLE_USER'), ('ROLE_STAFF'), ('ROLE_ADMIN');

-- ---------------------------------------------------------------------------
-- refresh_tokens — stored HASHED (SHA-256) so a DB leak cannot be replayed.
-- Rotated on every use; revoked_at set on rotation/logout for revocation.
-- ---------------------------------------------------------------------------
CREATE TABLE refresh_tokens (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash  VARCHAR(64)  NOT NULL,
    expires_at  TIMESTAMPTZ  NOT NULL,
    revoked_at  TIMESTAMPTZ,
    -- Set when this token is rotated, so token-reuse attacks can be detected.
    replaced_by BIGINT REFERENCES refresh_tokens (id) ON DELETE SET NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_refresh_tokens_token_hash UNIQUE (token_hash)
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens (user_id);
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens (expires_at);

-- ---------------------------------------------------------------------------
-- store_categories / store_items
-- ---------------------------------------------------------------------------
CREATE TABLE store_categories (
    id          BIGSERIAL PRIMARY KEY,
    slug        VARCHAR(64)  NOT NULL,
    name        VARCHAR(128) NOT NULL,
    description TEXT,
    sort_order  INT          NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_store_categories_slug UNIQUE (slug)
);

CREATE TABLE store_items (
    id            BIGSERIAL PRIMARY KEY,
    category_id   BIGINT       NOT NULL REFERENCES store_categories (id) ON DELETE RESTRICT,
    item_type     VARCHAR(16)  NOT NULL,
    slug          VARCHAR(96)  NOT NULL,
    name          VARCHAR(160) NOT NULL,
    description   TEXT,
    -- Prices in cents to avoid floating point money.
    price_cents   BIGINT       NOT NULL,
    image_url     VARCHAR(512),
    -- Subscriptions: billing period in days (NULL for one-off purchases).
    billing_period_days INT,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_store_items_slug UNIQUE (slug),
    CONSTRAINT ck_store_items_type  CHECK (item_type IN ('CAR', 'BUSINESS', 'MELEE', 'SUBSCRIPTION')),
    CONSTRAINT ck_store_items_price CHECK (price_cents >= 0),
    CONSTRAINT ck_store_items_billing CHECK (
        (item_type = 'SUBSCRIPTION' AND billing_period_days > 0)
        OR (item_type <> 'SUBSCRIPTION' AND billing_period_days IS NULL)
    )
);

CREATE INDEX idx_store_items_category_id ON store_items (category_id);
CREATE INDEX idx_store_items_active ON store_items (active);

-- ---------------------------------------------------------------------------
-- orders / order_items
-- Orders must survive item catalog edits, so order_items snapshots name/price.
-- ---------------------------------------------------------------------------
CREATE TABLE orders (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT      NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    status       VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    total_cents  BIGINT      NOT NULL,
    -- Mock payment reference; a real Tebex transaction id would live here.
    payment_ref  VARCHAR(128),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_orders_status CHECK (status IN ('PENDING', 'PAID', 'CANCELLED', 'REFUNDED')),
    CONSTRAINT ck_orders_total  CHECK (total_cents >= 0)
);

CREATE INDEX idx_orders_user_id ON orders (user_id);
CREATE INDEX idx_orders_status ON orders (status);

CREATE TABLE order_items (
    id                BIGSERIAL PRIMARY KEY,
    order_id          BIGINT       NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    store_item_id     BIGINT       REFERENCES store_items (id) ON DELETE SET NULL,
    item_name         VARCHAR(160) NOT NULL,
    unit_price_cents  BIGINT       NOT NULL,
    quantity          INT          NOT NULL DEFAULT 1,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_order_items_price    CHECK (unit_price_cents >= 0),
    CONSTRAINT ck_order_items_quantity CHECK (quantity > 0)
);

CREATE INDEX idx_order_items_order_id ON order_items (order_id);
CREATE INDEX idx_order_items_store_item_id ON order_items (store_item_id);

-- ---------------------------------------------------------------------------
-- support_tickets / support_messages
-- Ownership (user_id) is enforced in repository queries — see TicketService.
-- ---------------------------------------------------------------------------
CREATE TABLE support_tickets (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    subject    VARCHAR(200) NOT NULL,
    status     VARCHAR(16)  NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_support_tickets_status CHECK (status IN ('OPEN', 'PENDING', 'CLOSED'))
);

CREATE INDEX idx_support_tickets_user_id ON support_tickets (user_id);
CREATE INDEX idx_support_tickets_status ON support_tickets (status);

CREATE TABLE support_messages (
    id          BIGSERIAL PRIMARY KEY,
    ticket_id   BIGINT      NOT NULL REFERENCES support_tickets (id) ON DELETE CASCADE,
    sender_id   BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    -- Denormalised flag so staff replies render correctly even if the
    -- sender's role changes later.
    from_staff  BOOLEAN     NOT NULL DEFAULT FALSE,
    body        TEXT        NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_support_messages_body CHECK (length(body) BETWEEN 1 AND 4000)
);

CREATE INDEX idx_support_messages_ticket_id ON support_messages (ticket_id);
CREATE INDEX idx_support_messages_sender_id ON support_messages (sender_id);

-- ---------------------------------------------------------------------------
-- audit_log — staff/admin actions (who viewed/replied/modified what).
-- actor_id kept with ON DELETE SET NULL so audit history outlives accounts.
-- ---------------------------------------------------------------------------
CREATE TABLE audit_log (
    id           BIGSERIAL PRIMARY KEY,
    actor_id     BIGINT REFERENCES users (id) ON DELETE SET NULL,
    actor_name   VARCHAR(32)  NOT NULL,
    action       VARCHAR(64)  NOT NULL,
    target_type  VARCHAR(32)  NOT NULL,
    target_id    BIGINT,
    detail       TEXT,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_log_actor_id ON audit_log (actor_id);
CREATE INDEX idx_audit_log_target ON audit_log (target_type, target_id);
CREATE INDEX idx_audit_log_created_at ON audit_log (created_at);

-- ---------------------------------------------------------------------------
-- updated_at trigger — keeps updated_at fresh on every UPDATE.
-- ---------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION set_updated_at() RETURNS trigger AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DO $$
DECLARE
    t TEXT;
BEGIN
    FOREACH t IN ARRAY ARRAY[
        'users', 'roles', 'refresh_tokens', 'store_categories', 'store_items',
        'orders', 'order_items', 'support_tickets', 'support_messages'
    ]
    LOOP
        EXECUTE format(
            'CREATE TRIGGER trg_%s_updated_at BEFORE UPDATE ON %I
             FOR EACH ROW EXECUTE FUNCTION set_updated_at()', t, t);
    END LOOP;
END;
$$;
