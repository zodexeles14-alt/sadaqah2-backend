-- Run once in the Neon SQL editor. Safe to re-run (no DROP statements).

CREATE TABLE IF NOT EXISTS users (
    id            BIGSERIAL PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    created_at    TIMESTAMP DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS projects (
    id                  BIGSERIAL PRIMARY KEY,
    title               VARCHAR(120) NOT NULL,
    slug                VARCHAR(140) UNIQUE NOT NULL,
    category            VARCHAR(40) NOT NULL,
    short_description   TEXT NOT NULL,
    full_description    TEXT,
    cta_label           VARCHAR(50) DEFAULT 'DONATE NOW',
    cover_image_url     TEXT NOT NULL,
    preset_amount       DECIMAL(10, 2),
    preset_label        VARCHAR(100),
    unit_cost           DECIMAL(10, 2),
    impact_metric_label VARCHAR(100),
    impact_count        INTEGER DEFAULT 0,
    show_impact_stat    BOOLEAN DEFAULT FALSE,
    raised_amount       DECIMAL(12, 2) DEFAULT 0.00,
    is_featured         BOOLEAN DEFAULT TRUE,
    display_order       INTEGER DEFAULT 0,
    created_at          TIMESTAMP DEFAULT NOW(),
    updated_at          TIMESTAMP DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS donations (
    id              BIGSERIAL PRIMARY KEY,
    reference_code  VARCHAR(30) UNIQUE NOT NULL,
    project_id      BIGINT NULL REFERENCES projects(id) ON DELETE SET NULL,
    donor_name      VARCHAR(120) DEFAULT 'Anonymous',
    donor_email     VARCHAR(150) NOT NULL,
    donor_phone     VARCHAR(30),
    amount          DECIMAL(12, 2) NOT NULL,
    currency        VARCHAR(3) DEFAULT 'UGX',
    payment_gateway VARCHAR(30) NOT NULL,
    transaction_id  VARCHAR(120) UNIQUE NOT NULL,
    status          VARCHAR(20) DEFAULT 'pending',
    created_at      TIMESTAMP DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS transparency_updates (
    id         BIGSERIAL PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    title      VARCHAR(150) NOT NULL,
    summary    TEXT NOT NULL,
    location   VARCHAR(100),
    media_urls JSONB NOT NULL,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_projects_featured_order ON projects(is_featured, display_order);
CREATE INDEX IF NOT EXISTS idx_donations_project_id    ON donations(project_id);
CREATE INDEX IF NOT EXISTS idx_donations_status        ON donations(status);
CREATE INDEX IF NOT EXISTS idx_transparency_project_id ON transparency_updates(project_id);
