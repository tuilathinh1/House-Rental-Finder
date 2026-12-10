-- MySQL 8.0.16+ only. One-time migration for an existing schema that has NONE of
-- these named constraints. Back up and check existing rows before applying.
-- MySQL DDL commits independently; if a statement fails, inspect which earlier
-- statements succeeded before correcting the data and continuing.
-- Do not run after initializing a new database from schema.sql: checks are already present.

ALTER TABLE accounts
    ADD CONSTRAINT ck_accounts_role CHECK (role IN ('TENANT', 'LANDLORD', 'ADMIN'));

ALTER TABLE listings
    ADD CONSTRAINT ck_listings_values CHECK (monthly_rent >= 1 AND bedrooms BETWEEN 0 AND 100
        AND area BETWEEN 1 AND 100000 AND status IN ('AVAILABLE', 'ARCHIVED', 'PENDING', 'REJECTED'));

ALTER TABLE reviews
    ADD CONSTRAINT ck_reviews_rating CHECK (rating BETWEEN 1 AND 5);

ALTER TABLE viewing_requests
    ADD CONSTRAINT ck_viewing_status CHECK (status IN ('PENDING', 'CONFIRMED', 'DECLINED', 'CANCELLED', 'EXPIRED'));
