CREATE TYPE userrole AS ENUM ('USER','ADMIN');

CREATE TYPE cardstatus AS ENUM ('ACTIVE', 'BLOCKED', 'EXPIRED', 'REQUEST_BLOCK');

CREATE TABLE IF NOT EXISTS users
(
    user_id    UUID PRIMARY KEY,
    email      varchar(255)             NOT NULL UNIQUE,
    first_name VARCHAR(100)             NOT NULL,
    last_name  VARCHAR(100)             NOT NULL,
    role       userrole                NOT NULL,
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
    status           cardstatus              NOT NULL,
    updated_at       timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    balance          DECIMAL(15, 2)           NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_cards_owner FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE
);

