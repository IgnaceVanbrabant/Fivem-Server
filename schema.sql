-- =====================================================================
-- FiveM Roleplay Server Demo — Canonical PostgreSQL schema
-- ---------------------------------------------------------------------
-- This file is hand-authored and is the single source of truth for the
-- database structure. It is used verbatim as the Flyway baseline
-- migration (see backend/src/main/resources/db/migration/V1__baseline.sql
-- which is a copy of this file). No ORM auto-migration (ddl-auto) is used
-- in production — Hibernate is set to `validate` only.
--
-- Conventions:
--   * snake_case identifiers
--   * created_at / updated_at on every table (UTC, timestamptz)
--   * explicit foreign keys with deliberate ON DELETE behaviour
--   * indexes on foreign keys and hot query columns
--   * CHECK constraints for domain invariants (e.g. price >= 0)
-- =====================================================================

-- ---------------------------------------------------------------------
-- Extensions
-- ---------------------------------------------------------------------
CREATE EXTENSION IF NOT EXISTS "pgcrypto"; -- gen_random_uuid()

-- ---------------------------------------------------------------------
-- Enum-like domains implemented as CHECK constraints (portable, simple)
-- ---------------------------------------------------------------------

-- ---------------------------------------------------------------------
-- users
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(32)  NOT NULL,
    email           VARCHAR(255) NOT NULL,
    -- BCrypt hash (strength >= 12). NEVER stored or logged in plaintext.
    password_hash   VARCHAR(100) NOT NULL,
    display_name    VARCHAR(64),
    discord_id      VARCHAR(64),
    fivem_id        VARCHAR(64),
    -- Account lockout / brute-force protection
    failed_login_attempts INT NOT NULL DEFAULT 0,
    lockout_until   TIMESTAMPTZ,
    enabled         BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email    UNIQUE (email)
);

CREATE INDEX idx_users_email ON users (lower(email));

-- ---------------------------------------------------------------------
-- roles / user_roles (many-to-many)
-- Roles stored in DB and enforced by Spring Security + service layer.
-- ---------------------------------------------------------------------
CREATE TABLE roles (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(32) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_roles_name UNIQUE (name),
    CONSTRAINT chk_roles_name CHECK (name IN ('ROLE_USER', 'ROLE_STAFF', 'ROLE_ADMIN'))
);

CREATE TABLE user_roles (
    user_id     BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role_id     BIGINT NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE INDEX idx_user_roles_role_id ON user_roles (role_id);

-- ---------------------------------------------------------------------
-- refresh_tokens
-- Refresh tokens are stored HASHED (SHA-256) so they can be revoked and
-- so a DB leak does not expose usable tokens. Rotated on every use.
-- ---------------------------------------------------------------------
CREATE TABLE refresh_tokens (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash  VARCHAR(64) NOT NULL, -- SHA-256 hex of the opaque token
    expires_at  TIMESTAMPTZ NOT NULL,
    revoked     BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_refresh_token_hash UNIQUE (token_hash)
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens (user_id);
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens (expires_at);

-- ---------------------------------------------------------------------
-- store_categories
-- ---------------------------------------------------------------------
CREATE TABLE store_categories (
    id          BIGSERIAL PRIMARY KEY,
    slug        VARCHAR(48) NOT NULL,
    name        VARCHAR(64) NOT NULL,
    description TEXT,
    sort_order  INT NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_store_categories_slug UNIQUE (slug)
);

-- ---------------------------------------------------------------------
-- store_items
-- category enum: car / business / melee / subscription
-- price stored in integer minor units (cents) to avoid float issues.
-- ---------------------------------------------------------------------
CREATE TABLE store_items (
    id              BIGSERIAL PRIMARY KEY,
    category_id     BIGINT NOT NULL REFERENCES store_categories (id) ON DELETE RESTRICT,
    kind            VARCHAR(16) NOT NULL,
    slug            VARCHAR(96) NOT NULL,
    name            VARCHAR(128) NOT NULL,
    description     TEXT,
    price_cents     BIGINT NOT NULL,
    currency        VARCHAR(3) NOT NULL DEFAULT 'USD',
    image_url       VARCHAR(512),
    -- for subscriptions: billing period in days (NULL for one-off items)
    subscription_period_days INT,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_store_items_slug UNIQUE (slug),
    CONSTRAINT chk_store_items_kind CHECK (kind IN ('car', 'business', 'melee', 'subscription')),
    CONSTRAINT chk_store_items_price CHECK (price_cents >= 0),
    CONSTRAINT chk_store_items_sub_period CHECK (subscription_period_days IS NULL OR subscription_period_days > 0)
);

CREATE INDEX idx_store_items_category_id ON store_items (category_id);
CREATE INDEX idx_store_items_kind ON store_items (kind);
CREATE INDEX idx_store_items_active ON store_items (active);

-- ---------------------------------------------------------------------
-- orders
-- Each order belongs to exactly one user. Ownership is the anchor for
-- all BOLA/object-level authorization checks.
-- ---------------------------------------------------------------------
CREATE TABLE orders (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    status          VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    total_cents     BIGINT NOT NULL,
    currency        VARCHAR(3) NOT NULL DEFAULT 'USD',
    -- external reference for the mocked/stubbed Tebex payment
    payment_reference VARCHAR(128),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_orders_status CHECK (status IN ('PENDING', 'PAID', 'CANCELLED', 'REFUNDED')),
    CONSTRAINT chk_orders_total CHECK (total_cents >= 0)
);

CREATE INDEX idx_orders_user_id ON orders (user_id);
CREATE INDEX idx_orders_status ON orders (status);

-- ---------------------------------------------------------------------
-- order_items
-- Snapshot of item name/price at purchase time (items may change later).
-- ---------------------------------------------------------------------
CREATE TABLE order_items (
    id                  BIGSERIAL PRIMARY KEY,
    order_id            BIGINT NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    store_item_id       BIGINT REFERENCES store_items (id) ON DELETE SET NULL,
    item_name_snapshot  VARCHAR(128) NOT NULL,
    unit_price_cents    BIGINT NOT NULL,
    quantity            INT NOT NULL DEFAULT 1,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_order_items_qty CHECK (quantity > 0),
    CONSTRAINT chk_order_items_price CHECK (unit_price_cents >= 0)
);

CREATE INDEX idx_order_items_order_id ON order_items (order_id);
CREATE INDEX idx_order_items_store_item_id ON order_items (store_item_id);

-- ---------------------------------------------------------------------
-- support_tickets
-- A normal user may only ever access their own tickets. Repository
-- queries enforce `WHERE user_id = :authenticatedUserId`.
-- ---------------------------------------------------------------------
CREATE TABLE support_tickets (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    subject         VARCHAR(160) NOT NULL,
    status          VARCHAR(16) NOT NULL DEFAULT 'OPEN',
    -- staff member currently assigned (nullable)
    assigned_staff_id BIGINT REFERENCES users (id) ON DELETE SET NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_tickets_status CHECK (status IN ('OPEN', 'PENDING', 'CLOSED'))
);

CREATE INDEX idx_tickets_user_id ON support_tickets (user_id);
CREATE INDEX idx_tickets_status ON support_tickets (status);
CREATE INDEX idx_tickets_assigned_staff_id ON support_tickets (assigned_staff_id);

-- ---------------------------------------------------------------------
-- support_messages
-- Each message belongs to a ticket and has a sender. Server verifies the
-- sender is a participant (ticket owner) or a staff member.
-- ---------------------------------------------------------------------
CREATE TABLE support_messages (
    id              BIGSERIAL PRIMARY KEY,
    ticket_id       BIGINT NOT NULL REFERENCES support_tickets (id) ON DELETE CASCADE,
    sender_id       BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    -- convenience flag: was this authored by staff acting in a staff capacity
    from_staff      BOOLEAN NOT NULL DEFAULT FALSE,
    body            TEXT NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_messages_body CHECK (length(btrim(body)) > 0)
);

CREATE INDEX idx_messages_ticket_id ON support_messages (ticket_id);
CREATE INDEX idx_messages_sender_id ON support_messages (sender_id);

-- ---------------------------------------------------------------------
-- audit_log
-- Records privileged staff/admin actions: who did what to which resource.
-- ---------------------------------------------------------------------
CREATE TABLE audit_log (
    id              BIGSERIAL PRIMARY KEY,
    actor_user_id   BIGINT REFERENCES users (id) ON DELETE SET NULL,
    action          VARCHAR(64) NOT NULL,
    resource_type   VARCHAR(48) NOT NULL,
    resource_id     VARCHAR(64),
    detail          TEXT,
    ip_address      VARCHAR(64),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_actor ON audit_log (actor_user_id);
CREATE INDEX idx_audit_resource ON audit_log (resource_type, resource_id);
CREATE INDEX idx_audit_created_at ON audit_log (created_at);

-- =====================================================================
-- Seed data — roles (idempotent) and a small store catalogue.
-- Demo user/staff/admin accounts are seeded by the backend on startup
-- (see DataSeeder) so BCrypt hashes are generated with the configured
-- strength rather than being hard-coded here.
-- =====================================================================
INSERT INTO roles (name) VALUES ('ROLE_USER'), ('ROLE_STAFF'), ('ROLE_ADMIN')
    ON CONFLICT (name) DO NOTHING;

INSERT INTO store_categories (slug, name, description, sort_order) VALUES
    ('vehicles',      'Vehicles',      'Sports cars, off-roaders and everyday drivers for your character.', 1),
    ('businesses',    'Businesses',    'Own a piece of the city — legal (mostly) enterprises.',            2),
    ('melee',         'Melee Weapons', 'Cosmetic melee skins for roleplay flavour.',                       3),
    ('subscriptions', 'Subscriptions', 'Cosmetic & quality-of-life perks. No pay-to-win.',                 4)
    ON CONFLICT (slug) DO NOTHING;
