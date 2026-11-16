-- Preserve existing content and enable multiple help articles.
ALTER TABLE help_center MODIFY COLUMN id BIGINT NOT NULL AUTO_INCREMENT;
