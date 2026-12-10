-- MySQL 8.0.16+: only for an existing schema created before moderation/category.
-- Back up first and check SHOW CREATE TABLE listings. Run once; existing listings stay available.
ALTER TABLE listings DROP CHECK ck_listings_values;
ALTER TABLE listings ADD COLUMN category varchar(20) NOT NULL DEFAULT 'OTHER';
ALTER TABLE listings ADD CONSTRAINT ck_listings_values CHECK
  (monthly_rent >= 1 AND bedrooms BETWEEN 0 AND 100 AND area BETWEEN 1 AND 100000
   AND status IN ('AVAILABLE', 'ARCHIVED', 'PENDING', 'REJECTED'));
