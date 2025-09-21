ALTER TABLE cards
    ALTER COLUMN expiration_month TYPE INTEGER USING expiration_month::INTEGER,
    ALTER COLUMN expiration_year TYPE INTEGER USING expiration_year::INTEGER;

ALTER TABLE cards
    ADD CONSTRAINT chk_exp_month CHECK (expiration_month BETWEEN 1 AND 12),
    ADD CONSTRAINT chk_exp_year CHECK (expiration_year BETWEEN 0 AND 99);

ALTER TABLE users
    ADD COLUMN password VARCHAR(255) NOT NULL;