-- MySQL 8.0.16+. Apply ONCE to an existing pre-dimensions schema after backing up.
-- Do not run against a new schema.sql or a database already migrated by Hibernate.
-- Before running, inspect SHOW CREATE TABLE reviews and verify both columns and
-- both check names are absent. Existing reviews remain NULL: no ratings are invented.
ALTER TABLE reviews
    ADD COLUMN cleanliness INT NULL,
    ADD COLUMN accuracy INT NULL,
    ADD CONSTRAINT ck_reviews_cleanliness CHECK (cleanliness IS NULL OR cleanliness BETWEEN 1 AND 5),
    ADD CONSTRAINT ck_reviews_accuracy CHECK (accuracy IS NULL OR accuracy BETWEEN 1 AND 5);
