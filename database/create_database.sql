-- 智慧城市小程序数据库创建脚本
-- 创建数据库
DROP DATABASE IF EXISTS smartcity;
CREATE DATABASE smartcity DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smartcity;

-- 用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    openid VARCHAR(100) UNIQUE NOT NULL COMMENT '微信openid',
    unionid VARCHAR(100) UNIQUE COMMENT '微信unionid',
    nickname VARCHAR(50) COMMENT '用户昵称',
    avatar VARCHAR(500) COMMENT '头像URL',
    gender TINYINT COMMENT '性别：0-未知，1-男，2-女',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    real_name VARCHAR(50) COMMENT '真实姓名',
    id_card VARCHAR(20) COMMENT '身份证号',
    address VARCHAR(200) COMMENT '地址',
    city VARCHAR(50) COMMENT '城市',
    province VARCHAR(50) COMMENT '省份',
    country VARCHAR(50) COMMENT '国家',
    language VARCHAR(10) DEFAULT 'zh_CN' COMMENT '语言',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    points INT DEFAULT 0 COMMENT '积分',
    level TINYINT DEFAULT 1 COMMENT '用户等级',
    last_login_at DATETIME COMMENT '最后登录时间',
    login_count INT DEFAULT 0 COMMENT '登录次数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_openid (openid),
    INDEX idx_phone (phone),
    INDEX idx_id_card (id_card)
) COMMENT '用户表';

-- 养老机构表
CREATE TABLE elderly_institutions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '机构ID',
    name VARCHAR(100) NOT NULL COMMENT '机构名称',
    type VARCHAR(50) NOT NULL COMMENT '机构类型：综合型、医养结合、社区型',
    address VARCHAR(200) NOT NULL COMMENT '机构地址',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    contact_person VARCHAR(50) COMMENT '联系人',
    description TEXT COMMENT '机构描述',
    rating DECIMAL(3,1) DEFAULT 0.0 COMMENT '评分',
    bed_count INT DEFAULT 0 COMMENT '床位总数',
    available_beds INT DEFAULT 0 COMMENT '可用床位数',
    price_range VARCHAR(100) COMMENT '价格范围',
    latitude DECIMAL(10,8) COMMENT '纬度',
    longitude DECIMAL(11,8) COMMENT '经度',
    status ENUM('AVAILABLE', 'LIMITED', 'FULL', 'CLOSED') DEFAULT 'AVAILABLE' COMMENT '状态',
    license_number VARCHAR(100) COMMENT '许可证号',
    established_date DATE COMMENT '成立日期',
    staff_count INT DEFAULT 0 COMMENT '员工数量',
    medical_services BOOLEAN DEFAULT FALSE COMMENT '是否提供医疗服务',
    rehabilitation_services BOOLEAN DEFAULT FALSE COMMENT '是否提供康复服务',
    meal_services BOOLEAN DEFAULT FALSE COMMENT '是否提供餐饮服务',
    entertainment_services BOOLEAN DEFAULT FALSE COMMENT '是否提供娱乐服务',
    operating_hours VARCHAR(100) COMMENT '营业时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_rating (rating),
    INDEX idx_location (latitude, longitude)
) COMMENT '养老机构表';

-- 机构特色表
CREATE TABLE institution_features (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    institution_id BIGINT NOT NULL COMMENT '机构ID',
    feature VARCHAR(100) NOT NULL COMMENT '特色服务',
    FOREIGN KEY (institution_id) REFERENCES elderly_institutions(id) ON DELETE CASCADE
) COMMENT '机构特色表';

-- 机构图片表
CREATE TABLE institution_images (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    institution_id BIGINT NOT NULL COMMENT '机构ID',
    image_url VARCHAR(500) NOT NULL COMMENT '图片URL',
    FOREIGN KEY (institution_id) REFERENCES elderly_institutions(id) ON DELETE CASCADE
) COMMENT '机构图片表';

-- 养老服务预约表
CREATE TABLE elderly_appointments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '预约ID',
    appointment_no VARCHAR(32) UNIQUE NOT NULL COMMENT '预约编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    service_type VARCHAR(50) NOT NULL COMMENT '服务类型：居家养老、社区养老、机构养老、医养结合',
    institution_id BIGINT COMMENT '机构ID',
    institution_name VARCHAR(100) NOT NULL COMMENT '机构名称',
    appointment_date DATE NOT NULL COMMENT '预约日期',
    appointment_time TIME NOT NULL COMMENT '预约时间',
    applicant_name VARCHAR(50) NOT NULL COMMENT '申请人姓名',
    applicant_phone VARCHAR(20) NOT NULL COMMENT '申请人电话',
    applicant_address VARCHAR(200) NOT NULL COMMENT '申请人地址',
    elder_name VARCHAR(50) NOT NULL COMMENT '老人姓名',
    elder_age INT NOT NULL COMMENT '老人年龄',
    elder_gender ENUM('MALE', 'FEMALE') NOT NULL COMMENT '老人性别',
    elder_health_status VARCHAR(50) NOT NULL COMMENT '老人健康状况',
    remark TEXT COMMENT '备注信息',
    status ENUM('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING' COMMENT '预约状态',
    confirm_time DATETIME COMMENT '确认时间',
    complete_time DATETIME COMMENT '完成时间',
    cancel_time DATETIME COMMENT '取消时间',
    cancel_reason VARCHAR(200) COMMENT '取消原因',
    staff_id BIGINT COMMENT '处理人员ID',
    staff_name VARCHAR(50) COMMENT '处理人员姓名',
    feedback TEXT COMMENT '服务反馈',
    rating DECIMAL(3,1) COMMENT '服务评分',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_appointment_date (appointment_date),
    INDEX idx_institution_id (institution_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (institution_id) REFERENCES elderly_institutions(id) ON DELETE SET NULL
) COMMENT '养老服务预约表';

-- 家政公司表
CREATE TABLE housekeeping_companies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公司ID',
    name VARCHAR(100) NOT NULL COMMENT '公司名称',
    contact_person VARCHAR(50) NOT NULL COMMENT '联系人',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    work_time VARCHAR(100) COMMENT '工作时间',
    address VARCHAR(200) NOT NULL COMMENT '公司地址',
    rating DECIMAL(3,1) DEFAULT 0.0 COMMENT '评分',
    order_count INT DEFAULT 0 COMMENT '订单数量',
    description TEXT COMMENT '公司描述',
    license_number VARCHAR(100) COMMENT '营业执照号',
    established_date DATE COMMENT '成立日期',
    staff_count INT DEFAULT 0 COMMENT '员工数量',
    latitude DECIMAL(10,8) COMMENT '纬度',
    longitude DECIMAL(11,8) COMMENT '经度',
    status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') DEFAULT 'ACTIVE' COMMENT '状态',
    verified BOOLEAN DEFAULT FALSE COMMENT '是否已认证',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_verified (verified),
    INDEX idx_rating (rating),
    INDEX idx_location (latitude, longitude)
) COMMENT '家政公司表';

-- 家政公司服务表
CREATE TABLE company_services (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_id BIGINT NOT NULL COMMENT '公司ID',
    service VARCHAR(100) NOT NULL COMMENT '服务项目',
    FOREIGN KEY (company_id) REFERENCES housekeeping_companies(id) ON DELETE CASCADE
) COMMENT '家政公司服务表';

-- 家政公司图片表已移除，不再需要logo相关功能

-- 家政服务预约表
CREATE TABLE housekeeping_bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '预约ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    company_id BIGINT NOT NULL COMMENT '公司ID',
    service_type VARCHAR(50) NOT NULL COMMENT '服务类型',
    service_date DATE NOT NULL COMMENT '服务日期',
    service_time TIME NOT NULL COMMENT '服务时间',
    duration INT NOT NULL COMMENT '服务时长（小时）',
    contact_name VARCHAR(50) NOT NULL COMMENT '联系人姓名',
    contact_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    service_address VARCHAR(200) NOT NULL COMMENT '服务地址',
    special_requirements TEXT COMMENT '特殊要求',
    estimated_price DECIMAL(10,2) COMMENT '预估价格',
    actual_price DECIMAL(10,2) COMMENT '实际价格',
    status ENUM('PENDING', 'CONFIRMED', 'IN_SERVICE', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING' COMMENT '预约状态',
    confirm_time DATETIME COMMENT '确认时间',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    cancel_time DATETIME COMMENT '取消时间',
    cancel_reason VARCHAR(200) COMMENT '取消原因',
    staff_id BIGINT COMMENT '服务人员ID',
    staff_name VARCHAR(50) COMMENT '服务人员姓名',
    staff_phone VARCHAR(20) COMMENT '服务人员电话',
    rating DECIMAL(3,1) COMMENT '服务评分',
    feedback TEXT COMMENT '服务反馈',
    payment_status ENUM('UNPAID', 'PAID', 'REFUNDED') DEFAULT 'UNPAID' COMMENT '支付状态',
    payment_time DATETIME COMMENT '支付时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_company_id (company_id),
    INDEX idx_status (status),
    INDEX idx_service_date (service_date),
    INDEX idx_payment_status (payment_status),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES housekeeping_companies(id) ON DELETE CASCADE
) COMMENT '家政服务预约表';

-- 快递包裹表
CREATE TABLE express_packages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '包裹ID',
    user_id BIGINT COMMENT '用户ID',
    tracking_number VARCHAR(50) UNIQUE NOT NULL COMMENT '快递单号',
    company_code VARCHAR(20) NOT NULL COMMENT '快递公司代码',
    company_name VARCHAR(50) NOT NULL COMMENT '快递公司名称',
    sender_name VARCHAR(50) COMMENT '寄件人姓名',
    sender_phone VARCHAR(20) COMMENT '寄件人电话',
    sender_address VARCHAR(200) COMMENT '寄件人地址',
    receiver_name VARCHAR(50) COMMENT '收件人姓名',
    receiver_phone VARCHAR(20) COMMENT '收件人电话',
    receiver_address VARCHAR(200) COMMENT '收件人地址',
    status ENUM('PENDING', 'PICKED_UP', 'IN_TRANSIT', 'OUT_FOR_DELIVERY', 'DELIVERED', 'EXCEPTION', 'RETURNED') DEFAULT 'PENDING' COMMENT '快递状态',
    status_text VARCHAR(50) COMMENT '状态描述',
    current_location VARCHAR(100) COMMENT '当前位置',
    estimated_delivery DATETIME COMMENT '预计送达时间',
    actual_delivery DATETIME COMMENT '实际送达时间',
    weight DECIMAL(8,3) COMMENT '重量（kg）',
    volume DECIMAL(10,3) COMMENT '体积（cm³）',
    freight DECIMAL(10,2) COMMENT '运费',
    insurance_value DECIMAL(10,2) COMMENT '保价金额',
    signature_person VARCHAR(50) COMMENT '签收人',
    signature_time DATETIME COMMENT '签收时间',
    remark TEXT COMMENT '备注',
    last_update DATETIME COMMENT '最后更新时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_tracking_number (tracking_number),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_company_code (company_code),
    INDEX idx_receiver_phone (receiver_phone),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) COMMENT '快递包裹表';

-- 快递跟踪记录表
CREATE TABLE express_tracks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '跟踪记录ID',
    package_id BIGINT NOT NULL COMMENT '包裹ID',
    tracking_number VARCHAR(50) NOT NULL COMMENT '快递单号',
    track_time DATETIME NOT NULL COMMENT '跟踪时间',
    location VARCHAR(100) COMMENT '位置',
    status VARCHAR(50) NOT NULL COMMENT '状态描述',
    operator VARCHAR(50) COMMENT '操作员',
    phone VARCHAR(20) COMMENT '联系电话',
    remark TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_package_id (package_id),
    INDEX idx_tracking_number (tracking_number),
    INDEX idx_track_time (track_time),
    FOREIGN KEY (package_id) REFERENCES express_packages(id) ON DELETE CASCADE
) COMMENT '快递跟踪记录表';

-- 招聘职位表
CREATE TABLE recruitment_jobs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '职位ID',
    title VARCHAR(100) NOT NULL COMMENT '职位标题',
    company VARCHAR(100) NOT NULL COMMENT '公司名称',
    company_logo VARCHAR(500) COMMENT '公司logo',
    salary_range VARCHAR(50) COMMENT '薪资范围',
    location VARCHAR(100) NOT NULL COMMENT '工作地点',
    experience VARCHAR(50) COMMENT '经验要求',
    education VARCHAR(50) COMMENT '学历要求',
    job_type ENUM('FULL_TIME', 'PART_TIME', 'INTERNSHIP', 'CONTRACT') DEFAULT 'FULL_TIME' COMMENT '工作类型',
    category VARCHAR(50) NOT NULL COMMENT '职位分类',
    description TEXT COMMENT '职位描述',
    contact_person VARCHAR(50) COMMENT 'HR姓名',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    urgent BOOLEAN DEFAULT FALSE COMMENT '是否紧急',
    verified BOOLEAN DEFAULT FALSE COMMENT '是否已认证',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    apply_count INT DEFAULT 0 COMMENT '申请次数',
    status ENUM('ACTIVE', 'PAUSED', 'CLOSED', 'EXPIRED') DEFAULT 'ACTIVE' COMMENT '状态',
    publish_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    expire_time DATETIME COMMENT '过期时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_job_type (job_type),
    INDEX idx_status (status),
    INDEX idx_location (location),
    INDEX idx_publish_time (publish_time),
    INDEX idx_urgent (urgent),
    INDEX idx_verified (verified)
) COMMENT '招聘职位表';

-- 用户反馈表
CREATE TABLE user_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '反馈ID',
    user_id BIGINT COMMENT '用户ID，关联users表',
    feedback_type ENUM('suggestion', 'bug', 'complaint', 'other') NOT NULL DEFAULT 'suggestion' COMMENT '反馈类型：suggestion-功能建议，bug-问题反馈，complaint-服务投诉，other-其他',
    content TEXT NOT NULL COMMENT '反馈内容',
    contact_info VARCHAR(100) COMMENT '联系方式（手机号或邮箱）',
    images JSON COMMENT '相关截图路径列表，JSON格式存储',
    status ENUM('pending', 'processing', 'resolved', 'closed') DEFAULT 'pending' COMMENT '处理状态：pending-待处理，processing-处理中，resolved-已解决，closed-已关闭',
    priority ENUM('low', 'medium', 'high', 'urgent') DEFAULT 'medium' COMMENT '优先级：low-低，medium-中，high-高，urgent-紧急',
    admin_reply TEXT COMMENT '管理员回复',
    admin_id BIGINT COMMENT '处理管理员ID',
    processed_at DATETIME COMMENT '处理时间',
    resolved_at DATETIME COMMENT '解决时间',
    rating TINYINT COMMENT '用户满意度评分（1-5分）',
    tags VARCHAR(200) COMMENT '标签，逗号分隔',
    source VARCHAR(50) DEFAULT 'miniprogram' COMMENT '反馈来源：miniprogram-小程序，web-网页，app-APP',
    device_info VARCHAR(500) COMMENT '设备信息',
    version VARCHAR(50) COMMENT '应用版本',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_feedback_type (feedback_type),
    INDEX idx_status (status),
    INDEX idx_priority (priority),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) COMMENT '用户反馈表';

-- 职位要求表
CREATE TABLE job_requirements (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_id BIGINT NOT NULL COMMENT '职位ID',
    requirement VARCHAR(200) NOT NULL COMMENT '职位要求',
    FOREIGN KEY (job_id) REFERENCES recruitment_jobs(id) ON DELETE CASCADE
) COMMENT '职位要求表';

-- 职位福利表
CREATE TABLE job_benefits (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_id BIGINT NOT NULL COMMENT '职位ID',
    benefit VARCHAR(100) NOT NULL COMMENT '福利待遇',
    FOREIGN KEY (job_id) REFERENCES recruitment_jobs(id) ON DELETE CASCADE
) COMMENT '职位福利表';

-- 公司信息表
CREATE TABLE company_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_id BIGINT NOT NULL COMMENT '职位ID',
    info_key VARCHAR(50) NOT NULL COMMENT '信息键',
    info_value VARCHAR(200) NOT NULL COMMENT '信息值',
    FOREIGN KEY (job_id) REFERENCES recruitment_jobs(id) ON DELETE CASCADE
) COMMENT '公司信息表';

-- 小程序页面设置
CREATE TABLE IF NOT EXISTS profile_page_settings (
    id TINYINT PRIMARY KEY,
    banner_image VARCHAR(500) NOT NULL DEFAULT ''
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS news_page_settings (
    id TINYINT PRIMARY KEY,
    categories MEDIUMTEXT NULL,
    banner_image VARCHAR(500) NOT NULL DEFAULT ''
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 新闻资讯表
CREATE TABLE news (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '新闻ID',
    title VARCHAR(200) NOT NULL COMMENT '新闻标题',
    summary TEXT COMMENT '新闻摘要',
    content LONGTEXT NOT NULL COMMENT '新闻内容',
    supplement LONGTEXT COMMENT '副文本图文段落',
    image VARCHAR(500) COMMENT '封面图片',
    category VARCHAR(50) NOT NULL COMMENT '新闻分类',
    author VARCHAR(50) COMMENT '作者',
    source VARCHAR(100) COMMENT '来源',
    status ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED') DEFAULT 'DRAFT' COMMENT '状态',
    important BOOLEAN DEFAULT FALSE COMMENT '是否重要',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    like_count INT DEFAULT 0 COMMENT '点赞次数',
    comment_count INT DEFAULT 0 COMMENT '评论次数',
    publish_time DATETIME COMMENT '发布时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_publish_time (publish_time),
    INDEX idx_important (important),
    FULLTEXT idx_title_content (title, content)
) COMMENT '新闻资讯表';

-- 新闻图片表
CREATE TABLE news_images (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    news_id BIGINT NOT NULL COMMENT '新闻ID',
    image_url VARCHAR(500) NOT NULL COMMENT '图片URL',
    FOREIGN KEY (news_id) REFERENCES news(id) ON DELETE CASCADE
) COMMENT '新闻图片表';

-- 新闻标签表
CREATE TABLE news_tags (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    news_id BIGINT NOT NULL COMMENT '新闻ID',
    tag VARCHAR(50) NOT NULL COMMENT '标签',
    FOREIGN KEY (news_id) REFERENCES news(id) ON DELETE CASCADE
) COMMENT '新闻标签表';

-- 新闻点赞表
CREATE TABLE news_likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '点赞ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    news_id BIGINT NOT NULL COMMENT '新闻ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_news (user_id, news_id),
    INDEX idx_user_id (user_id),
    INDEX idx_news_id (news_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (news_id) REFERENCES news(id) ON DELETE CASCADE
) COMMENT '新闻点赞表';

-- 儿童帮扶申请表
CREATE TABLE children_assistance_applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申请ID',
    user_id BIGINT NOT NULL COMMENT '申请用户ID',
    application_no VARCHAR(32) UNIQUE NOT NULL COMMENT '申请编号',
    child_name VARCHAR(50) NOT NULL COMMENT '儿童姓名',
    child_age INT COMMENT '儿童年龄',
    guardian_name VARCHAR(50) NOT NULL COMMENT '监护人姓名',
    guardian_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    family_address VARCHAR(200) NOT NULL COMMENT '家庭住址',
    program_type VARCHAR(50) NOT NULL COMMENT '帮扶类型：生活补贴、医疗救助、教育资助、营养改善',
    situation_description TEXT NOT NULL COMMENT '情况描述',
    status ENUM('PENDING', 'REVIEWING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING' COMMENT '申请状态',
    status_remark VARCHAR(500) COMMENT '状态备注',
    review_time DATETIME COMMENT '审核时间',
    reviewer_name VARCHAR(50) COMMENT '审核人员姓名',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_application_no (application_no),
    INDEX idx_status (status),
    INDEX idx_program_type (program_type),
    INDEX idx_guardian_phone (guardian_phone),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) COMMENT '儿童帮扶申请表';

-- =============================================
-- 乡镇风采相关表
-- =============================================

-- 乡镇表
CREATE TABLE towns (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '乡镇ID',
    name VARCHAR(100) NOT NULL COMMENT '乡镇名称',
    short_desc VARCHAR(200) COMMENT '简短描述',
    description TEXT COMMENT '详细描述',
    image VARCHAR(500) COMMENT '乡镇主图片URL',
    images JSON COMMENT '乡镇详情轮播图',
    area DECIMAL(10,2) COMMENT '面积（平方公里）',
    population DECIMAL(8,2) COMMENT '人口（万人）',
    industry VARCHAR(100) COMMENT '主要产业',
    features JSON COMMENT '特色标签数组',
    attractions JSON COMMENT '主要景点数组',
    specialties JSON COMMENT '特产数组',
    location VARCHAR(200) COMMENT '地理位置',
    coordinates VARCHAR(100) COMMENT '经纬度坐标',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_address VARCHAR(300) COMMENT '联系地址',
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE' COMMENT '状态',
    sort_order INT DEFAULT 0 COMMENT '排序权重',
    view_count BIGINT DEFAULT 0 COMMENT '浏览次数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name),
    INDEX idx_industry (industry),
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order),
    INDEX idx_view_count (view_count),
    INDEX idx_created_at (created_at)
) COMMENT '乡镇信息表';

-- 景点表
CREATE TABLE attractions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '景点ID',
    town_id BIGINT NOT NULL COMMENT '所属乡镇ID',
    name VARCHAR(100) NOT NULL COMMENT '景点名称',
    short_desc VARCHAR(200) COMMENT '简短描述',
    description TEXT COMMENT '详细描述',
    image VARCHAR(500) COMMENT '景点主图片URL',
    images JSON COMMENT '景点图片数组',
    location VARCHAR(200) COMMENT '具体位置',
    coordinates VARCHAR(100) COMMENT '经纬度坐标',
    type VARCHAR(50) COMMENT '景点类型：自然景观、历史文化、农业观光等',
    rating DECIMAL(3,2) DEFAULT 0.0 COMMENT '评分（0-5分）',
    open_time VARCHAR(100) COMMENT '开放时间',
    ticket VARCHAR(100) COMMENT '门票价格',
    features JSON COMMENT '景点特色标签数组',
    best_season VARCHAR(100) COMMENT '最佳游览季节',
    facilities JSON COMMENT '配套设施数组',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    website VARCHAR(300) COMMENT '官方网站',
    status ENUM('ACTIVE', 'INACTIVE', 'MAINTENANCE') DEFAULT 'ACTIVE' COMMENT '状态',
    sort_order INT DEFAULT 0 COMMENT '排序权重',
    view_count BIGINT DEFAULT 0 COMMENT '浏览次数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_town_id (town_id),
    INDEX idx_name (name),
    INDEX idx_type (type),
    INDEX idx_rating (rating),
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order),
    INDEX idx_view_count (view_count),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (town_id) REFERENCES towns(id) ON DELETE CASCADE
) COMMENT '景点信息表';

-- 特产表
CREATE TABLE specialties (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '特产ID',
    town_id BIGINT NOT NULL COMMENT '所属乡镇ID',
    name VARCHAR(100) NOT NULL COMMENT '特产名称',
    short_desc VARCHAR(200) COMMENT '简短描述',
    description TEXT COMMENT '详细描述',
    image VARCHAR(500) COMMENT '特产主图片URL',
    images JSON COMMENT '特产图片数组',
    origin VARCHAR(100) COMMENT '产地',
    category VARCHAR(50) COMMENT '分类：酒类、工艺品、茶叶、农产品、食品等',
    price VARCHAR(100) COMMENT '价格范围',
    features JSON COMMENT '特产特色标签数组',
    season VARCHAR(100) COMMENT '产季/供应季节',
    certification JSON COMMENT '认证标识数组',
    nutritional_value TEXT COMMENT '营养价值/功效',
    storage_method TEXT COMMENT '保存方法',
    production_process TEXT COMMENT '制作工艺',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    purchase_channels JSON COMMENT '购买渠道数组',
    status ENUM('ACTIVE', 'INACTIVE', 'OUT_OF_STOCK') DEFAULT 'ACTIVE' COMMENT '状态',
    sort_order INT DEFAULT 0 COMMENT '排序权重',
    view_count BIGINT DEFAULT 0 COMMENT '浏览次数',
    sales_count BIGINT DEFAULT 0 COMMENT '销量',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_town_id (town_id),
    INDEX idx_name (name),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order),
    INDEX idx_view_count (view_count),
    INDEX idx_sales_count (sales_count),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (town_id) REFERENCES towns(id) ON DELETE CASCADE
) COMMENT '特产信息表';

-- =============================================
-- 乡镇风采测试数据
-- =============================================

-- 插入乡镇数据
INSERT INTO towns (name, short_desc, description, image, area, population, industry, features, attractions, specialties, location, coordinates, contact_phone, contact_address, status, sort_order) VALUES
('桃花镇', '桃花文化旅游小镇', '以桃花文化闻名的美丽乡镇，春季桃花盛开，吸引众多游客前来观赏。镇内有桃花园、桃花酒庄、民俗文化村等特色景点。', '/images/towns/taohuan.jpg', 85.60, 3.20, '旅游业', '["桃花节", "民俗文化", "生态旅游"]', '["桃花园", "桃花酒庄", "民俗文化村"]', '["桃花酒", "桃花糕", "桃花蜜"]', '位于市东北部', '118.12345,32.67890', '0512-12345678', '桃花镇政府大楼', 'ACTIVE', 100),
('古韵镇', '历史文化名镇', '保存完好的古建筑群，传承千年文化底蕴，是重要的历史文化遗产。古镇内有明清古街、传统手工艺作坊、古戏台等。', '/images/towns/guyun.jpg', 92.30, 2.80, '文化产业', '["古建筑", "非遗传承", "文化旅游"]', '["明清古街", "古戏台", "文庙"]', '["手工竹编", "传统糕点", "古法酿酒"]', '位于市西南部', '117.98765,32.54321', '0512-23456789', '古韵镇文化中心', 'ACTIVE', 90),
('绿水镇', '生态农业示范镇', '山清水秀的生态小镇，发展绿色农业和乡村旅游，环境优美。拥有有机茶园、生态农场、森林公园等自然景观。', '/images/towns/lvshui.jpg', 76.80, 4.10, '农业', '["生态农业", "有机种植", "森林旅游"]', '["有机茶园", "森林公园", "生态农场"]', '["有机茶叶", "山野菜", "蜂蜜"]', '位于市南部山区', '118.34567,32.12345', '0512-34567890', '绿水镇生态中心', 'ACTIVE', 80);

-- 插入景点数据
INSERT INTO attractions (town_id, name, short_desc, description, image, images, location, coordinates, type, rating, open_time, ticket, features, best_season, facilities, contact_phone, website, status, sort_order) VALUES
(1, '桃花园', '春季赏花胜地', '占地500亩的桃花园，每年春季桃花盛开，粉红色的花海吸引无数游客。园内设有观景台、休闲步道、摄影基地等设施。', '/images/attractions/taohuan-garden.jpg', '["/images/attractions/taohuan1.jpg", "/images/attractions/taohuan2.jpg"]', '桃花镇中心', '118.13456,32.67123', '自然景观', 4.80, '08:00-18:00', '免费', '["赏花", "摄影", "休闲"]', '春季（3-4月）', '["观景台", "休闲步道", "停车场", "卫生间"]', '0512-12345001', 'http://taohuan-garden.com', 'ACTIVE', 100),
(2, '明清古街', '历史文化街区', '保存完好的明清古建筑群，青石板路、古色古香的店铺、传统手工艺作坊，展现了古镇的历史风貌。', '/images/attractions/ancient-street.jpg', '["/images/attractions/ancient1.jpg", "/images/attractions/ancient2.jpg"]', '古韵镇老城区', '117.98123,32.54678', '历史文化', 4.70, '全天开放', '20元', '["古建筑", "文化体验", "购物"]', '四季皆宜', '["导游服务", "纪念品店", "茶馆", "小吃街"]', '0512-23456001', 'http://guyun-street.com', 'ACTIVE', 90),
(3, '有机茶园', '生态茶文化体验', '高山有机茶园，云雾缭绕，环境优美。游客可以体验采茶、制茶过程，品尝正宗的高山茶。', '/images/attractions/tea-garden.jpg', '["/images/attractions/tea1.jpg", "/images/attractions/tea2.jpg"]', '绿水镇东山', '118.35123,32.13456', '农业观光', 4.60, '07:00-17:00', '30元（含茶艺体验）', '["采茶体验", "茶艺表演", "品茶"]', '春秋两季', '["茶艺馆", "体验区", "商店", "休息区"]', '0512-34567001', 'http://lvshui-tea.com', 'ACTIVE', 80),
(3, '森林公园', '天然氧吧', '原始森林保护区，空气清新，负氧离子含量高。有登山步道、观景台、野生动物观察点等。', '/images/attractions/forest-park.jpg', '["/images/attractions/forest1.jpg", "/images/attractions/forest2.jpg"]', '绿水镇西山', '118.32789,32.11234', '自然景观', 4.90, '06:00-19:00', '25元', '["登山", "观景", "生态观察"]', '夏秋两季', '["登山步道", "观景台", "游客中心", "急救站"]', '0512-34567002', 'http://lvshui-forest.com', 'ACTIVE', 85);

-- 插入特产数据
INSERT INTO specialties (town_id, name, short_desc, description, image, images, origin, category, price, features, season, certification, nutritional_value, storage_method, production_process, contact_phone, purchase_channels, status, sort_order) VALUES
(1, '桃花酒', '桃花镇特色果酒', '采用优质桃花和当地山泉水酿制，口感清香甘甜，具有美容养颜的功效。每年桃花盛开时节限量酿制。', '/images/specialties/taohuan-wine.jpg', '["/images/specialties/wine1.jpg", "/images/specialties/wine2.jpg"]', '桃花镇', '酒类', '88元/瓶', '["天然酿制", "限量生产", "美容养颜"]', '春季限定', '["有机认证", "地理标志"]', '含有丰富的花青素和维生素，具有抗氧化功效', '阴凉干燥处保存，避免阳光直射', '选用优质桃花，采用传统酿造工艺，经过发酵、过滤、陈酿等工序', '0512-12345002', '["桃花镇游客中心", "官方网店", "当地特产店"]', 'ACTIVE', 100),
(2, '手工竹编', '古韵镇传统工艺品', '采用当地优质竹材，运用传统编织工艺制作。产品包括竹篮、竹席、装饰品等，工艺精美，实用性强。', '/images/specialties/bamboo-craft.jpg', '["/images/specialties/bamboo1.jpg", "/images/specialties/bamboo2.jpg"]', '古韵镇', '工艺品', '50-200元', '["纯手工制作", "环保材料", "传统工艺"]', '四季供应', '["非遗工艺", "手工认证"]', '环保天然，有益身心健康', '干燥通风处保存，防潮防虫', '选用3年生优质竹材，经过选材、劈篾、编织、整形等工序', '0512-23456002', '["古韵镇手工艺作坊", "文化街商铺", "网络平台"]', 'ACTIVE', 90),
(3, '有机茶叶', '绿水镇高山茶', '生长在海拔800米以上的高山茶园，云雾缭绕，茶叶品质优良。采用有机种植，无农药残留，口感清香回甘。', '/images/specialties/organic-tea.jpg', '["/images/specialties/tea1.jpg", "/images/specialties/tea2.jpg"]', '绿水镇', '茶叶', '120-300元/斤', '["有机种植", "高山云雾", "清香回甘"]', '春茶最佳', '["有机认证", "绿色食品"]', '富含茶多酚、氨基酸等营养成分，具有抗氧化、降脂等功效', '密封干燥保存，避免异味', '采用传统工艺，经过采摘、萎凋、杀青、揉捻、干燥等工序', '0512-34567003', '["绿水镇茶园直销", "茶叶专卖店", "电商平台"]', 'ACTIVE', 85),
(3, '野生蜂蜜', '绿水镇天然蜂蜜', '来自深山野生蜂群，蜜源丰富，包含多种野花精华。纯天然无添加，营养价值高，具有润肺止咳的功效。', '/images/specialties/wild-honey.jpg', '["/images/specialties/honey1.jpg", "/images/specialties/honey2.jpg"]', '绿水镇', '农产品', '80元/斤', '["野生采集", "纯天然", "营养丰富"]', '秋季采收', '["天然认证", "质量检测"]', '含有丰富的维生素、矿物质和酶类，具有润肺止咳、美容养颜的功效', '常温密封保存，避免高温', '野生蜂群自然酿造，人工采集，经过过滤、灌装等简单工序', '0512-34567004', '["绿水镇蜂农合作社", "农产品市场", "健康食品店"]', 'ACTIVE', 80),
(2, '传统糕点', '古韵镇老字号', '传承百年的制作工艺，选用优质面粉和天然配料。口味多样，包括桂花糕、绿豆糕、芝麻糕等，香甜可口。', '/images/specialties/traditional-cake.jpg', '["/images/specialties/cake1.jpg", "/images/specialties/cake2.jpg"]', '古韵镇', '食品', '25-50元/盒', '["百年工艺", "天然配料", "口味丰富"]', '四季供应', '["老字号", "食品安全"]', '含有蛋白质、碳水化合物等营养成分，口感香甜', '阴凉干燥处保存，开封后尽快食用', '选用优质面粉，采用传统手工制作工艺，经过和面、成型、烘烤等工序', '0512-23456003', '["古韵镇老字号糕点店", "特产专卖店", "节庆礼品店"]', 'ACTIVE', 75);

-- =============================================
-- 首页轮播图表
-- =============================================

-- 首页轮播图表
CREATE TABLE home_banners (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '轮播图ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    image VARCHAR(500) NOT NULL COMMENT '轮播图图片URL',
    link_url VARCHAR(500) COMMENT '跳转链接（可选）',
    sort_order INT DEFAULT 0 COMMENT '排序权重，数值越大越靠前',
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-启用，INACTIVE-禁用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order),
    INDEX idx_created_at (created_at)
) COMMENT '首页轮播图表';

-- 插入首页轮播图测试数据
INSERT INTO home_banners (title, image, link_url, sort_order, status) VALUES
('智慧城市服务', '/images/banner/smart-city.jpg', '/pages/services/services', 100, 'ACTIVE'),
('便民服务平台', '/images/banner/citizen-service.jpg', '/pages/services/services', 90, 'ACTIVE'),
('美丽乡村风光', '/images/banner/beautiful-village.jpg', '/pages/services/town-culture/town-culture', 80, 'ACTIVE'),
('数字化生活', '/images/banner/digital-life.jpg', NULL, 70, 'ACTIVE'),
('绿色生态城市', '/images/banner/green-city.jpg', NULL, 60, 'ACTIVE');

-- =============================================
-- 乡镇风采轮播图表
-- =============================================

-- 轮播图表
CREATE TABLE town_culture_banners (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '轮播图ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    subtitle VARCHAR(200) COMMENT '副标题',
    image VARCHAR(500) NOT NULL COMMENT '轮播图图片URL',
    link_type ENUM('town', 'attraction', 'specialty', 'external', 'none') NOT NULL DEFAULT 'none' COMMENT '链接类型',
    target_id BIGINT COMMENT '目标ID（当link_type为town/attraction/specialty时使用）',
    external_url VARCHAR(500) COMMENT '外部链接URL（当link_type为external时使用）',
    description TEXT COMMENT '详细描述',
    background_color VARCHAR(20) COMMENT '背景颜色',
    text_color VARCHAR(20) COMMENT '文字颜色',
    position ENUM('left', 'center', 'right') DEFAULT 'center' COMMENT '文字位置',
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE' COMMENT '状态',
    sort_order INT DEFAULT 0 COMMENT '排序权重',
    start_time DATETIME COMMENT '开始展示时间',
    end_time DATETIME COMMENT '结束展示时间',
    click_count BIGINT DEFAULT 0 COMMENT '点击次数',
    created_by VARCHAR(50) COMMENT '创建人',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order),
    INDEX idx_link_type (link_type),
    INDEX idx_target_id (target_id),
    INDEX idx_start_end_time (start_time, end_time),
    INDEX idx_created_at (created_at)
) COMMENT '乡镇风采轮播图表';

-- 插入轮播图测试数据
INSERT INTO town_culture_banners (title, subtitle, image, link_type, target_id, description, background_color, text_color, position, status, sort_order, start_time, end_time) VALUES
('美丽桃花镇', '春暖花开，桃花满园', '/images/banner/taohuan-banner.jpg', 'town', 1, '桃花镇是以桃花文化闻名的美丽乡镇，每年春季桃花盛开，吸引众多游客前来观赏。', '#FF69B4', '#FFFFFF', 'center', 'ACTIVE', 100, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('古韵文化街', '千年古镇，文化传承', '/images/banner/guyun-banner.jpg', 'attraction', 2, '明清古街保存完好的古建筑群，青石板路、古色古香的店铺，展现了古镇的历史风貌。', '#8B4513', '#FFFFFF', 'left', 'ACTIVE', 90, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('绿水有机茶', '高山云雾，香茗飘香', '/images/banner/tea-banner.jpg', 'specialty', 3, '绿水镇有机茶叶生长在海拔800米以上的高山茶园，云雾缭绕，茶叶品质优良。', '#228B22', '#FFFFFF', 'right', 'ACTIVE', 80, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('森林公园探秘', '天然氧吧，生态之旅', '/images/banner/forest-banner.jpg', 'attraction', 4, '原始森林保护区，空气清新，负氧离子含量高，是天然的氧吧。', '#006400', '#FFFFFF', 'center', 'ACTIVE', 70, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('乡村振兴成果展', '美丽乡村，幸福生活', '/images/banner/village-banner.jpg', 'external', NULL, '展示乡村振兴建设成果，美丽乡村新面貌。', '#4682B4', '#FFFFFF', 'center', 'ACTIVE', 60, '2024-01-01 00:00:00', '2024-12-31 23:59:59');

-- =============================================
-- 首页轮播图表
-- =============================================

-- 首页轮播图表
CREATE TABLE home_banners (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '轮播图ID',
    title VARCHAR(100) NOT NULL COMMENT '轮播图标题',
    image VARCHAR(500) NOT NULL COMMENT '轮播图图片URL',
    link_url VARCHAR(500) COMMENT '点击跳转链接',
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-启用，INACTIVE-禁用',
    sort_order INT DEFAULT 0 COMMENT '排序权重，数值越大越靠前',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order),
    INDEX idx_created_at (created_at)
) COMMENT '首页轮播图表';

-- 插入首页轮播图测试数据
INSERT INTO home_banners (title, image, link_url, status, sort_order) VALUES
('智慧城市服务平台', '/images/banner/smart-city.jpg', '/pages/services/services', 'ACTIVE', 100),
('便民服务大厅', '/images/banner/service-hall.jpg', '/pages/services/services', 'ACTIVE', 90),
('美丽乡村风光', '/images/banner/beautiful-village.jpg', '/pages/services/town-culture/town-culture', 'ACTIVE', 80),
('数字化政务服务', '/images/banner/digital-gov.jpg', '/pages/services/services', 'ACTIVE', 70),
('绿色生态发展', '/images/banner/green-ecology.jpg', '/pages/services/town-culture/town-culture', 'ACTIVE', 60);

-- =============================================
-- 三馆预约相关表
-- =============================================

-- 三馆预约表
CREATE TABLE venue_bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '预约ID',
    booking_number VARCHAR(32) UNIQUE NOT NULL COMMENT '预约编号',
    venue_name VARCHAR(100) NOT NULL COMMENT '预约场馆名称',
    booking_date DATE NOT NULL COMMENT '预约日期',
    time_slot VARCHAR(50) NOT NULL COMMENT '预约时间段',
    phone VARCHAR(20) NOT NULL COMMENT '预约电话',
    people_count INT DEFAULT 1 COMMENT '预约人数',
    purpose VARCHAR(200) COMMENT '预约目的',
    status ENUM('PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED') DEFAULT 'PENDING' COMMENT '预约状态',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_venue_name (venue_name),
    INDEX idx_booking_date (booking_date),
    INDEX idx_phone (phone),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) COMMENT '三馆预约表';

-- 插入测试预约数据
INSERT INTO venue_bookings (booking_number, venue_name, booking_date, time_slot, phone, people_count, purpose, status) VALUES
('BK202410170001', '市图书馆', '2024-10-20', '09:00-11:00', '13812345678', 2, '学习讨论', 'CONFIRMED'),
('BK202410170002', '市博物馆', '2024-10-21', '14:00-16:00', '13987654321', 1, '参观学习', 'CONFIRMED'),
('BK202410170003', '市文化馆', '2024-10-22', '16:00-18:00', '13611111111', 5, '排练活动', 'PENDING');

CREATE TABLE IF NOT EXISTS town_culture_page (
  id TINYINT PRIMARY KEY,
  pageTitle VARCHAR(200) NOT NULL DEFAULT '乡镇风采',
  searchHint VARCHAR(200) NOT NULL DEFAULT '搜索乡镇、景点、特产...',
  townTab VARCHAR(200) NOT NULL DEFAULT '乡镇介绍',
  townTitle VARCHAR(200) NOT NULL DEFAULT '乡镇风貌',
  townIntro VARCHAR(200) NOT NULL DEFAULT '探索美丽乡镇，感受乡村魅力',
  attractionTab VARCHAR(200) NOT NULL DEFAULT '景点推荐',
  attractionTitle VARCHAR(200) NOT NULL DEFAULT '景点推荐',
  attractionIntro VARCHAR(200) NOT NULL DEFAULT '发现美丽景点，享受自然风光',
  specialtyTab VARCHAR(200) NOT NULL DEFAULT '特产展示',
  specialtyTitle VARCHAR(200) NOT NULL DEFAULT '特产展示',
  specialtyIntro VARCHAR(200) NOT NULL DEFAULT '品味地方特色，体验乡土文化'
);
INSERT IGNORE INTO town_culture_page (id) VALUES (1);
