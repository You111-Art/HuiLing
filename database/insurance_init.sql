-- 保险服务数据库初始化脚本
-- 创建时间: 2024-10-13

-- 创建保险产品表
CREATE TABLE IF NOT EXISTS insurance_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '产品名称',
    code VARCHAR(50) UNIQUE COMMENT '产品代码',
    short_desc VARCHAR(200) COMMENT '简短描述',
    description TEXT COMMENT '详细描述',
    image VARCHAR(500) COMMENT '产品图片',
    images TEXT COMMENT '产品图片列表(JSON)',
    category ENUM('CROP', 'LIVESTOCK', 'EQUIPMENT', 'COMPREHENSIVE') DEFAULT 'CROP' COMMENT '产品类别',
    insurer VARCHAR(100) COMMENT '承保公司',
    coverage_items TEXT COMMENT '保障项目(JSON)',
    coverage_amount_min DECIMAL(15,2) COMMENT '最小保额',
    coverage_amount_max DECIMAL(15,2) COMMENT '最大保额',
    premium_rate DECIMAL(8,4) COMMENT '费率(%)',
    premium_calc_method ENUM('FIXED', 'PER_AREA', 'PER_HEAD', 'PERCENTAGE') DEFAULT 'PERCENTAGE' COMMENT '保费计算方式',
    unit VARCHAR(20) COMMENT '计量单位',
    term_months INT DEFAULT 12 COMMENT '保险期限(月)',
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE' COMMENT '产品状态',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category_status (category, status),
    INDEX idx_status_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保险产品表';

-- 创建保单表
CREATE TABLE IF NOT EXISTS insurance_policies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL COMMENT '产品ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    policy_number VARCHAR(50) UNIQUE NOT NULL COMMENT '保单号',
    insured_name VARCHAR(100) NOT NULL COMMENT '投保人姓名',
    id_card VARCHAR(20) COMMENT '身份证号',
    phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(200) COMMENT '地址',
    farm_type VARCHAR(50) COMMENT '农场类型',
    area_size DECIMAL(10,2) COMMENT '投保面积(亩)',
    livestock_count INT COMMENT '牲畜数量',
    insured_items TEXT COMMENT '投保项目(JSON)',
    sum_assured DECIMAL(15,2) NOT NULL COMMENT '保险金额',
    premium DECIMAL(15,2) NOT NULL COMMENT '保费',
    start_date DATE NOT NULL COMMENT '保险开始日期',
    end_date DATE NOT NULL COMMENT '保险结束日期',
    purchase_channel ENUM('ONLINE', 'OFFLINE') DEFAULT 'ONLINE' COMMENT '购买渠道',
    status ENUM('PENDING_PAYMENT', 'ACTIVE', 'EXPIRED', 'CANCELLED') DEFAULT 'ACTIVE' COMMENT '保单状态',
    claim_count INT DEFAULT 0 COMMENT '理赔次数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (product_id) REFERENCES insurance_products(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_user_id (user_id),
    INDEX idx_policy_number (policy_number),
    INDEX idx_status (status),
    INDEX idx_end_date (end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保单表';

-- 创建理赔申请表
CREATE TABLE IF NOT EXISTS insurance_claims (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    policy_id BIGINT NOT NULL COMMENT '保单ID',
    claim_number VARCHAR(50) UNIQUE NOT NULL COMMENT '理赔号',
    claim_type ENUM('CROP_DISEASE', 'NATURAL_DISASTER', 'LIVESTOCK_DISEASE', 'ACCIDENT', 'OTHER') DEFAULT 'OTHER' COMMENT '理赔类型',
    incident_date DATE NOT NULL COMMENT '事故发生日期',
    incident_location VARCHAR(200) COMMENT '事故发生地点',
    loss_description TEXT COMMENT '损失描述',
    loss_amount_estimated DECIMAL(15,2) COMMENT '预估损失金额',
    status ENUM('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'PAID', 'CLOSED') DEFAULT 'SUBMITTED' COMMENT '理赔状态',
    audit_notes TEXT COMMENT '审核备注',
    payout_amount DECIMAL(15,2) COMMENT '赔付金额',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (policy_id) REFERENCES insurance_policies(id),
    INDEX idx_policy_id (policy_id),
    INDEX idx_claim_number (claim_number),
    INDEX idx_status (status),
    INDEX idx_incident_date (incident_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='理赔申请表';

-- 创建理赔材料表
CREATE TABLE IF NOT EXISTS claim_materials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    claim_id BIGINT NOT NULL COMMENT '理赔ID',
    material_type ENUM('PHOTO', 'CERTIFICATE', 'REPORT', 'INVOICE', 'OTHER') NOT NULL COMMENT '材料类型',
    url VARCHAR(500) NOT NULL COMMENT '文件URL',
    description VARCHAR(200) COMMENT '材料描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (claim_id) REFERENCES insurance_claims(id) ON DELETE CASCADE,
    INDEX idx_claim_id (claim_id),
    INDEX idx_material_type (material_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='理赔材料表';

-- 插入初始保险产品数据
INSERT INTO insurance_products (name, code, short_desc, description, category, insurer, coverage_items, coverage_amount_min, coverage_amount_max, premium_rate, premium_calc_method, unit, term_months, sort_order) VALUES
('种植业保险', 'CROP_001', '保障农作物因自然灾害造成的损失', '保障农作物因自然灾害、病虫害造成的损失，涵盖旱灾、洪涝、风灾、雹灾、冻灾等，以及主要病虫害导致的减产。', 'CROP', '中国人民财产保险股份有限公司', '["自然灾害", "病虫害", "意外事故"]', 1000.00, 100000.00, 3.50, 'PERCENTAGE', '亩', 12, 1),
('养殖业保险', 'LIVESTOCK_001', '保障畜禽养殖因疫病造成的损失', '保障畜禽养殖因疫病、自然灾害造成的损失，涵盖禽流感、非洲猪瘟等重大疫病，以及因自然灾害导致的畜禽死亡。', 'LIVESTOCK', '中国人民财产保险股份有限公司', '["疫病", "自然灾害", "意外死亡"]', 500.00, 50000.00, 4.00, 'PER_HEAD', '头', 12, 2),
('农机具保险', 'EQUIPMENT_001', '保障农业机械设备损失', '保障农业机械设备因火灾、爆炸、碰撞、倾覆等意外事故造成的损失，以及因自然灾害导致的设备损坏。', 'EQUIPMENT', '中华联合财产保险股份有限公司', '["火灾爆炸", "碰撞倾覆", "自然灾害", "盗抢"]', 5000.00, 500000.00, 2.80, 'PERCENTAGE', '台', 12, 3),
('综合农业保险', 'COMPREHENSIVE_001', '全方位农业风险保障', '综合保障种植业、养殖业、农机具等多种农业风险，提供一站式保险服务，降低农业生产综合风险。', 'COMPREHENSIVE', '太平洋财产保险股份有限公司', '["种植风险", "养殖风险", "设备风险", "收入损失"]', 10000.00, 1000000.00, 5.00, 'PERCENTAGE', '份', 12, 4);

-- 插入示例保单数据（用于测试）
INSERT INTO insurance_policies (product_id, user_id, policy_number, insured_name, phone, address, farm_type, area_size, sum_assured, premium, start_date, end_date, status) VALUES
(1, 1, 'NY2024031500001', '张三', '138****5678', '甘肃省定西市安定区永定西路123号', '粮食作物', 10.00, 50000.00, 1750.00, '2024-03-16', '2025-03-15', 'ACTIVE'),
(2, 1, 'NY2024031500002', '李四', '139****1234', '甘肃省定西市临洮县洮阳镇1号', '畜牧养殖', 5.00, 30000.00, 1200.00, '2023-03-11', '2024-03-10', 'EXPIRED');

-- 插入示例理赔记录（用于测试）
INSERT INTO insurance_claims (policy_id, claim_number, claim_type, incident_date, incident_location, loss_description, loss_amount_estimated, status, payout_amount) VALUES
(1, 'CL2024081500001', 'NATURAL_DISASTER', '2024-08-15', '甘肃省定西市安定区永定西路123号农田', '暴雨灾害导致作物受损，约30%减产', 15000.00, 'PAID', 8000.00),
(1, 'CL2024070100001', 'CROP_DISEASE', '2024-07-01', '甘肃省定西市安定区永定西路123号农田', '虫害导致部分减产，约10%损失', 5000.00, 'UNDER_REVIEW', NULL);

-- 创建索引优化查询性能
CREATE INDEX idx_policies_user_status ON insurance_policies(user_id, status);
CREATE INDEX idx_claims_policy_status ON insurance_claims(policy_id, status);
CREATE INDEX idx_products_category_status_sort ON insurance_products(category, status, sort_order);

-- 添加触发器：自动更新保单状态
DELIMITER //
CREATE TRIGGER update_policy_status_on_expiry
BEFORE UPDATE ON insurance_policies
FOR EACH ROW
BEGIN
    IF NEW.end_date < CURDATE() AND NEW.status = 'ACTIVE' THEN
        SET NEW.status = 'EXPIRED';
    END IF;
END//
DELIMITER ;

-- 创建视图：保单统计
CREATE VIEW policy_statistics AS
SELECT 
    p.category,
    COUNT(pol.id) as total_policies,
    SUM(pol.sum_assured) as total_sum_assured,
    SUM(pol.premium) as total_premium,
    COUNT(CASE WHEN pol.status = 'ACTIVE' THEN 1 END) as active_policies,
    COUNT(CASE WHEN pol.status = 'EXPIRED' THEN 1 END) as expired_policies
FROM insurance_products p
LEFT JOIN insurance_policies pol ON p.id = pol.product_id
GROUP BY p.category;

-- 创建视图：理赔统计
CREATE VIEW claim_statistics AS
SELECT 
    c.status,
    COUNT(c.id) as claim_count,
    SUM(c.loss_amount_estimated) as total_estimated_loss,
    SUM(c.payout_amount) as total_payout,
    AVG(DATEDIFF(c.updated_at, c.created_at)) as avg_processing_days
FROM insurance_claims c
GROUP BY c.status;

COMMIT;
