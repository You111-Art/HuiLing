-- 在已有数据库中执行，保留原封面及所有已有记录。
SET @town_gallery_sql = IF(EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'towns' AND column_name = 'images'
), 'SELECT 1', 'ALTER TABLE towns ADD COLUMN images JSON NULL');
PREPARE town_gallery_stmt FROM @town_gallery_sql;
EXECUTE town_gallery_stmt;
DEALLOCATE PREPARE town_gallery_stmt;
