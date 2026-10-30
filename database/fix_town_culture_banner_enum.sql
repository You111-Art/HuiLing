-- 修复 town_culture_banners 表的枚举字段大小写问题
-- 将小写枚举值统一改为大写，与 Java 实体枚举定义保持一致

-- 1. 修改 link_type 字段：先改为 VARCHAR，更新数据，再改回 ENUM
ALTER TABLE town_culture_banners MODIFY COLUMN link_type VARCHAR(20) NOT NULL DEFAULT 'NONE';

UPDATE town_culture_banners SET link_type = UPPER(link_type);

ALTER TABLE town_culture_banners MODIFY COLUMN link_type 
    ENUM('TOWN', 'ATTRACTION', 'SPECIALTY', 'EXTERNAL', 'NONE') NOT NULL DEFAULT 'NONE';

-- 2. 修改 position 字段
ALTER TABLE town_culture_banners MODIFY COLUMN position VARCHAR(20) DEFAULT 'CENTER';

UPDATE town_culture_banners SET position = UPPER(position) WHERE position IS NOT NULL;

ALTER TABLE town_culture_banners MODIFY COLUMN position 
    ENUM('LEFT', 'CENTER', 'RIGHT') DEFAULT 'CENTER';

-- 3. 验证结果
SELECT id, title, link_type, position, status FROM town_culture_banners;
