ALTER TABLE cards
    ADD COLUMN expiration_date timestamp with time zone;

UPDATE cards
SET expiration_date = created_at + interval '5 years';

ALTER TABLE cards
    DROP COLUMN expiration_month,
    DROP COLUMN expiration_year;

ALTER TABLE cards
    ALTER COLUMN expiration_date SET NOT NULL;