-- MySQL: apply once to an older database after backup and schema inspection.
-- Old requests keep NULL because the original submission time is not known.
-- Do not apply if created_at already exists or if using the current schema.sql.
ALTER TABLE viewing_requests ADD COLUMN created_at datetime(6) NULL;
