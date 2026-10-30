-- 家政服务数据库表结构优化脚本
-- 基于前端需求分析，对现有表结构进行完善

USE smartcity;

-- 1. 家政公司表添加缺失字段
ALTER TABLE housekeeping_companies 
ADD COLUMN hourly_rate DECIMAL(8,2) DEFAULT 50.00 COMMENT '小时费率',
ADD COLUMN service_areas TEXT COMMENT '服务区域（JSON数组）',
ADD COLUMN business_hours VARCHAR(100) DEFAULT '08:00-20:00' COMMENT '营业时间',
ADD COLUMN min_service_hours INT DEFAULT 2 COMMENT '最少服务小时数',
ADD COLUMN advance_booking_days INT DEFAULT 1 COMMENT '需要提前预约天数';

-- 2. 家政服务预约表添加缺失字段  
ALTER TABLE housekeeping_bookings
ADD COLUMN booking_no VARCHAR(32) UNIQUE COMMENT '预约编号',
ADD COLUMN service_fee DECIMAL(10,2) COMMENT '服务费',
ADD COLUMN material_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '材料费',
ADD COLUMN total_fee DECIMAL(10,2) COMMENT '总费用',
ADD COLUMN hourly_rate DECIMAL(8,2) COMMENT '小时费率',
ADD COLUMN service_description TEXT COMMENT '服务描述',
ADD COLUMN urgent BOOLEAN DEFAULT FALSE COMMENT '是否加急服务',
ADD COLUMN urgent_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '加急费用';

-- 3. 创建家政服务人员表（前端需要）
CREATE TABLE housekeeping_staff (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '服务人员ID',
    company_id BIGINT NOT NULL COMMENT '所属公司ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    avatar VARCHAR(500) COMMENT '头像URL',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    gender ENUM('MALE', 'FEMALE') NOT NULL COMMENT '性别',
    age INT COMMENT '年龄',
    experience_years INT DEFAULT 0 COMMENT '工作经验（年）',
    specialties JSON COMMENT '专业技能（JSON数组）',
    certifications JSON COMMENT '持有证书（JSON数组）',
    rating DECIMAL(3,1) DEFAULT 0.0 COMMENT '评分',
    service_count INT DEFAULT 0 COMMENT '服务次数',
    introduction TEXT COMMENT '个人介绍',
    id_card VARCHAR(20) COMMENT '身份证号（加密存储）',
    health_certificate VARCHAR(100) COMMENT '健康证编号',
    background_check BOOLEAN DEFAULT FALSE COMMENT '是否通过背景调查',
    status ENUM('ACTIVE', 'INACTIVE', 'BUSY', 'ON_LEAVE') DEFAULT 'ACTIVE' COMMENT '状态',
    hourly_rate DECIMAL(8,2) COMMENT '个人小时费率',
    available_hours JSON COMMENT '可服务时间段（JSON）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_company_id (company_id),
    INDEX idx_status (status),
    INDEX idx_rating (rating),
    INDEX idx_specialties ((CAST(specialties AS CHAR(255) ARRAY))),
    FOREIGN KEY (company_id) REFERENCES housekeeping_companies(id) ON DELETE CASCADE
) COMMENT '家政服务人员表';

-- 4. 创建服务类别表
CREATE TABLE housekeeping_categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon VARCHAR(500) COMMENT '分类图标URL',
    description TEXT COMMENT '分类描述',
    base_price DECIMAL(8,2) COMMENT '基础价格',
    unit VARCHAR(20) DEFAULT 'hour' COMMENT '计价单位：hour-小时, service-次, day-天',
    sort_order INT DEFAULT 0 COMMENT '排序权重',
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE' COMMENT '状态',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order)
) COMMENT '家政服务分类表';

-- 5. 创建服务评价表
CREATE TABLE housekeeping_reviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    booking_id BIGINT NOT NULL COMMENT '预约ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    company_id BIGINT NOT NULL COMMENT '公司ID',
    staff_id BIGINT COMMENT '服务人员ID',
    rating DECIMAL(3,1) NOT NULL COMMENT '评分',
    service_quality DECIMAL(3,1) COMMENT '服务质量评分',
    punctuality DECIMAL(3,1) COMMENT '准时性评分',
    professionalism DECIMAL(3,1) COMMENT '专业性评分',
    attitude DECIMAL(3,1) COMMENT '服务态度评分',
    content TEXT COMMENT '评价内容',
    images JSON COMMENT '评价图片（JSON数组）',
    reply TEXT COMMENT '商家回复',
    reply_time DATETIME COMMENT '回复时间',
    is_anonymous BOOLEAN DEFAULT FALSE COMMENT '是否匿名评价',
    helpful_count INT DEFAULT 0 COMMENT '有用数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_booking_id (booking_id),
    INDEX idx_user_id (user_id),
    INDEX idx_company_id (company_id),
    INDEX idx_staff_id (staff_id),
    INDEX idx_rating (rating),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (booking_id) REFERENCES housekeeping_bookings(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES housekeeping_companies(id) ON DELETE CASCADE,
    FOREIGN KEY (staff_id) REFERENCES housekeeping_staff(id) ON DELETE SET NULL
) COMMENT '家政服务评价表';

-- 6. 创建服务区域表
CREATE TABLE housekeeping_service_areas (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '服务区域ID',
    company_id BIGINT NOT NULL COMMENT '公司ID',
    area_name VARCHAR(100) NOT NULL COMMENT '区域名称',
    area_code VARCHAR(20) COMMENT '区域代码',
    extra_fee DECIMAL(8,2) DEFAULT 0.00 COMMENT '额外费用',
    min_order_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低起订金额',
    delivery_time INT DEFAULT 60 COMMENT '预计到达时间（分钟）',
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE' COMMENT '状态',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_company_id (company_id),
    INDEX idx_area_code (area_code),
    INDEX idx_status (status),
    FOREIGN KEY (company_id) REFERENCES housekeeping_companies(id) ON DELETE CASCADE
) COMMENT '家政服务区域表';

-- 添加索引优化
ALTER TABLE housekeeping_bookings ADD INDEX idx_booking_no (booking_no);
ALTER TABLE housekeeping_bookings ADD INDEX idx_contact_phone (contact_phone);
ALTER TABLE housekeeping_bookings ADD INDEX idx_created_at (created_at);

-- 插入服务分类数据
INSERT INTO housekeeping_categories (name, icon, description, base_price, unit, sort_order, status) VALUES
('保洁服务', '/images/categories/cleaning.png', '家庭保洁、深度清洁、开荒保洁', 50.00, 'hour', 100, 'ACTIVE'),
('月嫂服务', '/images/categories/maternity.png', '产妇护理、新生儿护理、月子餐制作', 200.00, 'day', 90, 'ACTIVE'),
('育儿嫂', '/images/categories/childcare.png', '婴幼儿照护、早教启蒙、辅食制作', 150.00, 'day', 80, 'ACTIVE'),
('养老护理', '/images/categories/eldercare.png', '老人生活照料、医疗护理、陪伴聊天', 120.00, 'day', 70, 'ACTIVE'),
('家电维修', '/images/categories/repair.png', '家电故障维修、安装调试', 80.00, 'service', 60, 'ACTIVE'),
('管道疏通', '/images/categories/plumbing.png', '下水道疏通、管道维修', 100.00, 'service', 50, 'ACTIVE'),
('搬家服务', '/images/categories/moving.png', '家庭搬迁、物品打包、家具拆装', 300.00, 'service', 40, 'ACTIVE'),
('园艺服务', '/images/categories/gardening.png', '花草养护、园艺设计、绿植租赁', 60.00, 'hour', 30, 'ACTIVE');

-- 生成预约编号的函数（如果数据库支持）
DELIMITER //
CREATE FUNCTION generate_booking_no() RETURNS VARCHAR(32)
READS SQL DATA
DETERMINISTIC
BEGIN
    DECLARE booking_no VARCHAR(32);
    DECLARE current_date VARCHAR(8);
    DECLARE random_num VARCHAR(6);
    
    SET current_date = DATE_FORMAT(NOW(), '%Y%m%d');
    SET random_num = LPAD(FLOOR(RAND() * 1000000), 6, '0');
    SET booking_no = CONCAT('HK', current_date, random_num);
    
    RETURN booking_no;
END//
DELIMITER ;
