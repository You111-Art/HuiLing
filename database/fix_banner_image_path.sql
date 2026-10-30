-- 修复上传图片路径格式不一致的问题
-- 将 banners/2026-05/xxx.jpg 格式统一为 /images/banners/2026-05/xxx.jpg
-- 执行前请备份 home_banners 表

UPDATE home_banners
SET image = CONCAT('/images/', image)
WHERE image NOT LIKE '/images/%'
  AND image NOT LIKE 'http%'
  AND image IS NOT NULL
  AND image != '';

-- 验证结果
SELECT id, title, image FROM home_banners ORDER BY id;
