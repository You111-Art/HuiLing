-- 初始化家政服务分类数据
-- 如果已有数据则跳过

INSERT IGNORE INTO housekeeping_categories (id, name, icon, description, base_price, unit, sort_order, status, created_at, updated_at)
VALUES
(1, '保洁',   '🧹', '家庭日常保洁、深度清洁服务',   50.00, 'hour', 100, 'ACTIVE', NOW(), NOW()),
(2, '月嫂',   '👶', '专业月子护理、新生儿照护',      200.00, 'hour', 90,  'ACTIVE', NOW(), NOW()),
(3, '育儿嫂', '🍼', '婴幼儿日常照护、早教陪伴',      130.00, 'hour', 80,  'ACTIVE', NOW(), NOW()),
(4, '养老护理','🏥', '老人日常照护、康复护理',         80.00, 'hour', 70,  'ACTIVE', NOW(), NOW()),
(5, '家电维修','🔧', '空调、冰箱、洗衣机等家电维修',  100.00, 'time', 60,  'ACTIVE', NOW(), NOW()),
(6, '管道疏通','🚿', '下水道、马桶、水管疏通维修',    150.00, 'time', 50,  'ACTIVE', NOW(), NOW());
