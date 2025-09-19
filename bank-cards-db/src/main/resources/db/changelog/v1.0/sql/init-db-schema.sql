CREATE SCHEMA IF NOT EXISTS bankcards_schema;
SET search_path TO bankcards_schema;

CREATE TYPE user_role AS ENUM ('USER','ADMIN');

CREATE TYPE card_status AS ENUM ('ACTIVE', 'BLOCKED', 'EXPIRED');

CREATE TABLE IF NOT EXISTS users
(
    user_id    UUID PRIMARY KEY,
    email      varchar(255)             NOT NULL UNIQUE,
    first_name VARCHAR(100)             NOT NULL,
    last_name  VARCHAR(100)             NOT NULL,
    role       user_role                NOT NULL,
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cards
(
    card_id          UUID PRIMARY KEY,
    created_at       timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    card_number      VARCHAR(16)              NOT NULL,
    user_id          UUID                     NOT NULL,
    expiration_month SMALLINT                 NOT NULL CHECK (expiration_month BETWEEN 1 AND 12),
    expiration_year  SMALLINT                 NOT NULL CHECK (expiration_year >= EXTRACT(YEAR FROM CURRENT_DATE)),
    status           card_status              NOT NULL,
    updated_at       timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    balance          DECIMAL(15, 2)           NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_cards_owner FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE
);

