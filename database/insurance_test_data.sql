-- 保险服务测试数据脚本
-- 用于测试保险购买功能

-- 插入测试用户（如果不存在）
INSERT IGNORE INTO users (id, username, phone, nickname, avatar, created_at, updated_at) VALUES
(1, 'test_user', '13812345678', '测试用户', '', NOW(), NOW()),
(2, 'test_user2', '13987654321', '测试用户2', '', NOW(), NOW());

-- 确保保险产品数据存在
INSERT IGNORE INTO insurance_products (id, name, code, short_desc, description, category, insurer, coverage_items, coverage_amount_min, coverage_amount_max, premium_rate, premium_calc_method, unit, term_months, status, sort_order, created_at, updated_at) VALUES
(1, '种植业保险', 'CROP_001', '保障农作物因自然灾害造成的损失', '保障农作物因自然灾害、病虫害造成的损失，涵盖旱灾、洪涝、风灾、雹灾、冻灾等，以及主要病虫害导致的减产。', 'CROP', '中国人民财产保险股份有限公司', '["自然灾害", "病虫害", "意外事故"]', 1000.00, 100000.00, 3.50, 'PERCENTAGE', '亩', 12, 'ACTIVE', 1, NOW(), NOW()),
(2, '养殖业保险', 'LIVESTOCK_001', '保障畜禽养殖因疫病造成的损失', '保障畜禽养殖因疫病、自然灾害造成的损失，涵盖禽流感、非洲猪瘟等重大疫病，以及因自然灾害导致的畜禽死亡。', 'LIVESTOCK', '中国人民财产保险股份有限公司', '["疫病", "自然灾害", "意外死亡"]', 500.00, 50000.00, 4.00, 'PER_HEAD', '头', 12, 'ACTIVE', 2, NOW(), NOW()),
(3, '农机具保险', 'EQUIPMENT_001', '保障农业机械设备损失', '保障农业机械设备因火灾、爆炸、碰撞、倾覆等意外事故造成的损失，以及因自然灾害导致的设备损坏。', 'EQUIPMENT', '中华联合财产保险股份有限公司', '["火灾爆炸", "碰撞倾覆", "自然灾害", "盗抢"]', 5000.00, 500000.00, 2.80, 'PERCENTAGE', '台', 12, 'ACTIVE', 3, NOW(), NOW()),
(4, '综合农业保险', 'COMPREHENSIVE_001', '全方位农业风险保障', '综合保障种植业、养殖业、农机具等多种农业风险，提供一站式保险服务，降低农业生产综合风险。', 'COMPREHENSIVE', '太平洋财产保险股份有限公司', '["种植风险", "养殖风险", "设备风险", "收入损失"]', 10000.00, 1000000.00, 5.00, 'PERCENTAGE', '份', 12, 'ACTIVE', 4, NOW(), NOW());

-- 清理可能存在的测试保单数据
DELETE FROM insurance_policies WHERE user_id IN (1, 2) AND policy_number LIKE 'TEST_%';

-- 插入一些测试保单数据
INSERT INTO insurance_policies (product_id, user_id, policy_number, insured_name, phone, address, farm_type, area_size, sum_assured, premium, start_date, end_date, status, created_at, updated_at) VALUES
(1, 1, 'TEST_NY2024101300001', '测试用户', '13812345678', '甘肃省定西市安定区测试地址123号', '粮食作物', 10.00, 50000.00, 1750.00, '2024-03-16', '2025-03-15', 'ACTIVE', NOW(), NOW());

COMMIT;
