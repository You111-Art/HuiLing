-- 已有数据库升级时执行，新建表脚本已包含副文本。
ALTER TABLE news ADD COLUMN supplement LONGTEXT NULL;
ALTER TABLE investment_articles ADD COLUMN supplement LONGTEXT NULL;
