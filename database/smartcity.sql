/*
 Navicat Premium Data Transfer

 Source Server         : mysql8
 Source Server Type    : MySQL
 Source Server Version : 80012 (8.0.12)
 Source Host           : localhost:3306
 Source Schema         : smartcity

 Target Server Type    : MySQL
 Target Server Version : 80012 (8.0.12)
 File Encoding         : 65001

 Date: 28/10/2026 14:57:13
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for admin_users
-- ----------------------------
DROP TABLE IF EXISTS `admin_users`;
CREATE TABLE `admin_users`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '联系手机号',
    username VARCHAR(50) UNIQUE,
    password_hash VARCHAR(100),
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '昵称',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像URL',
  `role` enum('SUPER_ADMIN','ADMIN','CUSTOMER_SERVICE','TOWN_CULTURE','GOVERNMENT_SERVICE','READONLY') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'ADMIN' COMMENT '角色',
  `status` enum('PENDING','ACTIVE','DISABLED') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待审批 ACTIVE已启用 DISABLED已禁用',
  `last_login_at` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `login_count` int(11) NULL DEFAULT 0 COMMENT '登录次数',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `phone`(`phone` ASC) USING BTREE,
  INDEX `idx_phone`(`phone` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '后台管理员账号表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of admin_users
-- ----------------------------
INSERT INTO `admin_users` (id,phone,nickname,real_name,avatar,role,status,last_login_at,login_count,remark,created_at,updated_at) VALUES (1, '13800138000', '超级管理员', '系统管理员', NULL, 'SUPER_ADMIN', 'ACTIVE', '2026-10-28 09:17:07', 3, NULL, '2026-05-15 10:34:22', '2026-10-28 09:17:07');
INSERT INTO `admin_users` (id,phone,nickname,real_name,avatar,role,status,last_login_at,login_count,remark,created_at,updated_at) VALUES (2, '13800138001', '乐芙兰', NULL, NULL, 'ADMIN', 'PENDING', NULL, 0, NULL, '2026-05-15 10:41:06', '2026-05-15 10:41:06');

-- ----------------------------
-- Table structure for attractions
-- ----------------------------
DROP TABLE IF EXISTS `attractions`;
CREATE TABLE `attractions`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `best_season` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `coordinates` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `facilities` json NULL,
  `features` json NULL,
  `image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `images` json NULL,
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `open_time` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `rating` decimal(3, 2) NULL DEFAULT NULL,
  `short_desc` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `sort_order` int(11) NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `ticket` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `town_id` bigint(20) NOT NULL,
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `view_count` bigint(20) NULL DEFAULT NULL,
  `website` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of attractions
-- ----------------------------
INSERT INTO `attractions` VALUES (1, '夏秋两季', '0512-34567002', '118.32789,32.11234', '2025-09-16 11:46:10.000000', '原始森林保护区，空气清新，负氧离子含量高。有登山步道、观景台、野生动物观察点等。', '[\"登山步道\", \"观景台\", \"游客中心\", \"急救站\"]', '[\"登山\", \"观景\", \"生态观察\"]', '/images/towns/lake.jpg', '[\"/images/specialties/tea1.jpg\", \"/images/specialties/tea2.jpg\"]', '绿水镇西山', '森林公园', '06:00-19:00', 4.90, '天然氧吧', 85, 'ACTIVE', '25元', 3, '自然景观', '2025-09-16 11:47:01.000000', 50, 'http://lvshui-forest.com');
INSERT INTO `attractions` VALUES (2, '四季皆宜', '0512-23456001', '117.98123,32.54678', '2025-10-16 13:48:18.000000', '保存完好的明清古建筑群，青石板路、古色古香的店铺、传统手工艺作坊，展现了古镇的历史风貌。', '[\"导游服务\", \"纪念品店\", \"茶馆\", \"小吃街\"]', '[\"古建筑\", \"文化体验\", \"购物\"]', '/images/towns/night.jpg', '[\"/images/attractions/ancient1.jpg\", \"/images/attractions/ancient2.jpg\"]', '古韵镇老城区', '明清古街', '全天开放', 4.70, '历史文化古街', 90, 'ACTIVE', '20元', 2, '历史文化', '2025-10-16 13:48:42.000000', 50, 'http://guyun-street.com');

-- ----------------------------
-- Table structure for children_assistance_applications
-- ----------------------------
DROP TABLE IF EXISTS `children_assistance_applications`;
CREATE TABLE `children_assistance_applications`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `application_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `child_age` int(11) NULL DEFAULT NULL,
  `child_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `family_address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `guardian_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `guardian_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `program_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `review_time` datetime(6) NULL DEFAULT NULL,
  `reviewer_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `situation_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `status_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_o536rd6hgsdi4hvh3lgyuy3h7`(`application_no` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of children_assistance_applications
-- ----------------------------
INSERT INTO `children_assistance_applications` VALUES (1, 'CA854098827657', 12, '小圆', '2025-09-16 09:16:49.882718', '甘肃省兰州市城关区雁西中路', '慧慧', '13369326958', '教育资助', NULL, NULL, '吾幼时即嗜学，家贫，无从致书以观\n天大寒，砚冰坚，手指不可屈伸', 'PENDING', NULL, '2025-09-16 09:16:49.882718', 123);
INSERT INTO `children_assistance_applications` VALUES (2, 'CA397549982051', 8, '小圆', '2025-09-28 14:09:14.998159', '甘肃省定西市安定区', '张筱原', '13369329647', '生活补贴', NULL, NULL, '贫困家庭，申请帮扶', 'PENDING', NULL, '2025-09-28 14:09:14.998159', 123);
INSERT INTO `children_assistance_applications` VALUES (3, 'CA929522771077', 5, '慧慧', '2025-10-15 09:49:12.277570', '甘肃省定西市安定区', '张筱原', '13369329647', '营养改善', '2026-05-13 09:04:58.568000', '138****8000', '家庭拮据，收入来源不稳定，申请帮扶', 'APPROVED', '', '2026-05-13 09:04:58.571000', 123);

-- ----------------------------
-- Table structure for claim_materials
-- ----------------------------
DROP TABLE IF EXISTS `claim_materials`;
CREATE TABLE `claim_materials`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `material_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `claim_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FK9bsja6p7p6l2fqd946e5m2s6b`(`claim_id` ASC) USING BTREE,
  CONSTRAINT `FK9bsja6p7p6l2fqd946e5m2s6b` FOREIGN KEY (`claim_id`) REFERENCES `insurance_claims` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of claim_materials
-- ----------------------------

-- ----------------------------
-- Table structure for company_images
-- ----------------------------
DROP TABLE IF EXISTS `company_images`;
CREATE TABLE `company_images`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `company_id` bigint(20) NOT NULL COMMENT '公司ID',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图片URL',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKjioncvkd42g0xgdab90qq3c1s`(`company_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '家政公司图片表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of company_images
-- ----------------------------
INSERT INTO `company_images` VALUES (1, 1, '/images/companies/yangguang_company1.jpg');
INSERT INTO `company_images` VALUES (2, 1, '/images/companies/yangguang_company2.jpg');
INSERT INTO `company_images` VALUES (3, 2, '/images/companies/jiahewan_company1.jpg');
INSERT INTO `company_images` VALUES (4, 2, '/images/companies/jiahewan_company2.jpg');
INSERT INTO `company_images` VALUES (5, 3, '/images/companies/wenxin_company1.jpg');
INSERT INTO `company_images` VALUES (6, 3, '/images/companies/wenxin_company2.jpg');

-- ----------------------------
-- Table structure for company_info
-- ----------------------------
DROP TABLE IF EXISTS `company_info`;
CREATE TABLE `company_info`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) NOT NULL COMMENT '职位ID',
  `info_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '信息键',
  `info_value` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '信息值',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FK67xf32xcbeqboggcxfxrb23q7`(`job_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '公司信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of company_info
-- ----------------------------
INSERT INTO `company_info` VALUES (1, 1, '公司规模', '100-500人');
INSERT INTO `company_info` VALUES (2, 1, '融资阶段', 'B轮');
INSERT INTO `company_info` VALUES (3, 1, '行业', '互联网');
INSERT INTO `company_info` VALUES (4, 2, '公司规模', '50-100人');
INSERT INTO `company_info` VALUES (5, 2, '成立时间', '2015年');
INSERT INTO `company_info` VALUES (6, 2, '行业', '贸易');
INSERT INTO `company_info` VALUES (7, 3, '公司规模', '20-50人');
INSERT INTO `company_info` VALUES (8, 3, '成立时间', '2018年');
INSERT INTO `company_info` VALUES (9, 3, '行业', '餐饮');
INSERT INTO `company_info` VALUES (10, 4, '公司规模', '200-500人');
INSERT INTO `company_info` VALUES (11, 4, '融资阶段', 'C轮');
INSERT INTO `company_info` VALUES (12, 4, '行业', '软件开发');
INSERT INTO `company_info` VALUES (13, 5, '公司规模', '30-100人');
INSERT INTO `company_info` VALUES (14, 5, '成立时间', '2016年');
INSERT INTO `company_info` VALUES (15, 5, '行业', '广告传媒');

-- ----------------------------
-- Table structure for company_services
-- ----------------------------
DROP TABLE IF EXISTS `company_services`;
CREATE TABLE `company_services`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `company_id` bigint(20) NOT NULL COMMENT '公司ID',
  `service` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '服务项目',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FK5ooo8dhbr5k5ulceohvvshovt`(`company_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '家政公司服务表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of company_services
-- ----------------------------
INSERT INTO `company_services` VALUES (1, 1, '家庭保洁');
INSERT INTO `company_services` VALUES (2, 1, '月嫂服务');
INSERT INTO `company_services` VALUES (3, 1, '育儿嫂');
INSERT INTO `company_services` VALUES (4, 1, '老人陪护');
INSERT INTO `company_services` VALUES (5, 1, '钟点工');
INSERT INTO `company_services` VALUES (6, 2, '深度清洁');
INSERT INTO `company_services` VALUES (7, 2, '家电清洗');
INSERT INTO `company_services` VALUES (8, 2, '搬家服务');
INSERT INTO `company_services` VALUES (9, 2, '收纳整理');
INSERT INTO `company_services` VALUES (10, 2, '宠物照护');
INSERT INTO `company_services` VALUES (11, 3, '日常保洁');
INSERT INTO `company_services` VALUES (12, 3, '病人护理');
INSERT INTO `company_services` VALUES (13, 3, '家庭烹饪');
INSERT INTO `company_services` VALUES (14, 3, '衣物洗护');
INSERT INTO `company_services` VALUES (15, 3, '园艺服务');

-- ----------------------------
-- Table structure for elderly_appointments
-- ----------------------------
DROP TABLE IF EXISTS `elderly_appointments`;
CREATE TABLE `elderly_appointments`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `service_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '服务类型：居家养老、社区养老、机构养老、医养结合',
  `institution_id` bigint(20) NULL DEFAULT NULL COMMENT '机构ID',
  `institution_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '机构名称',
  `appointment_date` date NOT NULL COMMENT '预约日期',
  `appointment_time` time NOT NULL COMMENT '预约时间',
  `applicant_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '申请人姓名',
  `applicant_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '申请人电话',
  `applicant_address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '申请人地址',
  `elder_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '老人姓名',
  `elder_age` int(11) NOT NULL COMMENT '老人年龄',
  `elder_gender` enum('MALE','FEMALE') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '老人性别',
  `elder_health_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '老人健康状况',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '备注信息',
  `status` enum('PENDING','CONFIRMED','COMPLETED','CANCELLED') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'PENDING' COMMENT '预约状态',
  `confirm_time` datetime NULL DEFAULT NULL COMMENT '确认时间',
  `complete_time` datetime NULL DEFAULT NULL COMMENT '完成时间',
  `cancel_time` datetime NULL DEFAULT NULL COMMENT '取消时间',
  `cancel_reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '取消原因',
  `staff_id` bigint(20) NULL DEFAULT NULL COMMENT '处理人员ID',
  `staff_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '处理人员姓名',
  `feedback` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '服务反馈',
  `rating` decimal(3, 1) NULL DEFAULT NULL COMMENT '服务评分',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `appointment_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_f1sb11b1r9uew7nvo5o1c0w73`(`appointment_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_appointment_date`(`appointment_date`) USING BTREE,
  INDEX `idx_institution_id`(`institution_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '养老服务预约表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of elderly_appointments
-- ----------------------------
INSERT INTO `elderly_appointments` VALUES (10, 34, '医养结合', 3, '幸福晚年之家', '2026-05-14', '09:00:00', '钟离', '18300102020', '璃月港2号', '钟米', 63, 'MALE', '轻度失能', '希望好好保养一下', 'CONFIRMED', '2026-05-12 15:51:05', NULL, NULL, NULL, 35, '系统管理员', NULL, NULL, '2026-05-12 15:33:37', '2026-05-12 15:51:05', 'YL20260512153336006');

-- ----------------------------
-- Table structure for elderly_institutions
-- ----------------------------
DROP TABLE IF EXISTS `elderly_institutions`;
CREATE TABLE `elderly_institutions`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '机构ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '机构名称',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '机构类型：综合型、医养结合、社区型',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '机构地址',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '联系电话',
  `contact_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '机构描述',
  `rating` decimal(3, 1) NULL DEFAULT 0.0 COMMENT '评分',
  `bed_count` int(11) NULL DEFAULT 0 COMMENT '床位总数',
  `available_beds` int(11) NULL DEFAULT 0 COMMENT '可用床位数',
  `price_range` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '价格范围',
  `latitude` decimal(10, 8) NULL DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(11, 8) NULL DEFAULT NULL COMMENT '经度',
  `status` enum('AVAILABLE','LIMITED','FULL','CLOSED') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'AVAILABLE' COMMENT '状态',
  `license_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '许可证号',
  `established_date` date NULL DEFAULT NULL COMMENT '成立日期',
  `staff_count` int(11) NULL DEFAULT 0 COMMENT '员工数量',
  `medical_services` tinyint(1) NULL DEFAULT 0 COMMENT '是否提供医疗服务',
  `rehabilitation_services` tinyint(1) NULL DEFAULT 0 COMMENT '是否提供康复服务',
  `meal_services` tinyint(1) NULL DEFAULT 0 COMMENT '是否提供餐饮服务',
  `entertainment_services` tinyint(1) NULL DEFAULT 0 COMMENT '是否提供娱乐服务',
  `operating_hours` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '营业时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_type`(`type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_rating`(`rating`) USING BTREE,
  INDEX `idx_location`(`latitude`, `longitude`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '养老机构表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of elderly_institutions
-- ----------------------------
INSERT INTO `elderly_institutions` VALUES (1, '阳光老年公寓', '综合型', '兰州市城关区康乐路123号', '0931-1234567', '张经理', '专业的综合型养老机构，提供全方位的养老服务', 4.8, 200, 15, '3500-6000元/月', NULL, NULL, 'AVAILABLE', NULL, NULL, 0, 1, 1, 1, 1, '24小时', '2025-08-28 15:18:31', '2025-08-28 15:18:31');
INSERT INTO `elderly_institutions` VALUES (3, '幸福晚年之家', '社区型', '兰州市安宁区幸福路789号', '0931-3456789', '王经理', '温馨的社区型养老机构，让老人感受家的温暖', 4.7, 100, 12, '2800-4500元/月', NULL, NULL, 'AVAILABLE', NULL, NULL, 0, 0, 1, 1, 1, '06:00-22:00', '2025-08-28 15:18:31', '2025-08-28 15:18:31');
INSERT INTO `elderly_institutions` VALUES (4, '开心快乐公寓', '综合型', '定西市安定区漳县街80-1号', '0932-4589665', '张筱原', '提供充足的情绪价值，保持心情愉悦、身心舒畅', 5.0, 300, 56, '4500-8000元/月', NULL, NULL, 'AVAILABLE', NULL, NULL, 0, 1, 1, 1, 1, '07:00-22:00', '2025-10-20 11:08:48', '2025-10-20 11:09:00');

-- ----------------------------
-- Table structure for express_packages
-- ----------------------------
DROP TABLE IF EXISTS `express_packages`;
CREATE TABLE `express_packages`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `actual_delivery` datetime(6) NULL DEFAULT NULL,
  `company_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `company_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `current_location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `estimated_delivery` datetime(6) NULL DEFAULT NULL,
  `freight` decimal(10, 2) NULL DEFAULT NULL,
  `insurance_value` decimal(10, 2) NULL DEFAULT NULL,
  `last_update` datetime(6) NULL DEFAULT NULL,
  `receiver_address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `receiver_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `receiver_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `sender_address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `sender_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `sender_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `signature_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `signature_time` datetime(6) NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status_text` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `tracking_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `updated_at` datetime(6) NULL DEFAULT NULL,
  `user_id` bigint(20) NULL DEFAULT NULL,
  `volume` decimal(10, 3) NULL DEFAULT NULL,
  `weight` decimal(8, 3) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_or17tpmu14os71pg3e0umqej1`(`tracking_number` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of express_packages
-- ----------------------------

-- ----------------------------
-- Table structure for express_tracks
-- ----------------------------
DROP TABLE IF EXISTS `express_tracks`;
CREATE TABLE `express_tracks`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `operator` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `package_id` bigint(20) NOT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `track_time` datetime(6) NOT NULL,
  `tracking_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKhmfv65jytrnlvb6y9k2d7j867`(`package_id` ASC) USING BTREE,
  CONSTRAINT `FKhmfv65jytrnlvb6y9k2d7j867` FOREIGN KEY (`package_id`) REFERENCES `express_packages` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of express_tracks
-- ----------------------------

-- ----------------------------
-- Table structure for feedback_images
-- ----------------------------
DROP TABLE IF EXISTS `feedback_images`;
CREATE TABLE `feedback_images`  (
  `feedback_id` bigint(20) NOT NULL,
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  INDEX `FK5fbrr0mp8td26u0q3qv775v17`(`feedback_id` ASC) USING BTREE,
  CONSTRAINT `FK5fbrr0mp8td26u0q3qv775v17` FOREIGN KEY (`feedback_id`) REFERENCES `user_feedback` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of feedback_images
-- ----------------------------

-- ----------------------------
-- Table structure for fraud_case_prevention
-- ----------------------------
DROP TABLE IF EXISTS `fraud_case_prevention`;
CREATE TABLE `fraud_case_prevention`  (
  `case_id` bigint(20) NOT NULL,
  `measure` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `measure_order` int(11) NOT NULL DEFAULT 0,
  INDEX `idx_case_id`(`case_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fraud_case_prevention
-- ----------------------------
INSERT INTO `fraud_case_prevention` VALUES (1, '公检法机关不会通过电话办案', 0);
INSERT INTO `fraud_case_prevention` VALUES (1, '不存在所谓的\"安全账户\"', 1);
INSERT INTO `fraud_case_prevention` VALUES (1, '遇到此类电话立即挂断', 2);
INSERT INTO `fraud_case_prevention` VALUES (1, '可拨打110或相关部门官方电话核实', 3);
INSERT INTO `fraud_case_prevention` VALUES (2, '正规退款不需要提供银行卡密码', 0);
INSERT INTO `fraud_case_prevention` VALUES (2, '退款应通过官方平台进行', 1);
INSERT INTO `fraud_case_prevention` VALUES (2, '不要点击陌生链接', 2);
INSERT INTO `fraud_case_prevention` VALUES (2, '接到此类电话主动联系官方客服确认', 3);
INSERT INTO `fraud_case_prevention` VALUES (3, '高收益必然伴随高风险', 0);
INSERT INTO `fraud_case_prevention` VALUES (3, '正规投资平台需要相关资质', 1);
INSERT INTO `fraud_case_prevention` VALUES (3, '不要相信群友的投资推荐', 2);
INSERT INTO `fraud_case_prevention` VALUES (3, '投资前要充分了解风险', 3);
INSERT INTO `fraud_case_prevention` VALUES (4, '网络交友需要谨慎核实身份', 0);
INSERT INTO `fraud_case_prevention` VALUES (4, '不要轻易相信网友的投资建议', 1);
INSERT INTO `fraud_case_prevention` VALUES (4, '涉及金钱往来要格外小心', 2);
INSERT INTO `fraud_case_prevention` VALUES (4, '保持理性，不要被感情冲昏头脑', 3);
INSERT INTO `fraud_case_prevention` VALUES (5, '正规兼职不需要垫付资金', 0);
INSERT INTO `fraud_case_prevention` VALUES (5, '刷单本身就是违法行为', 1);
INSERT INTO `fraud_case_prevention` VALUES (5, '不要相信高薪轻松的工作', 2);
INSERT INTO `fraud_case_prevention` VALUES (5, '选择兼职要通过正规渠道', 3);
INSERT INTO `fraud_case_prevention` VALUES (6, '涉及转账要电话确认', 0);
INSERT INTO `fraud_case_prevention` VALUES (6, '不要仅凭微信头像判断身份', 1);
INSERT INTO `fraud_case_prevention` VALUES (6, '谨慎处理紧急转账要求', 2);
INSERT INTO `fraud_case_prevention` VALUES (6, '建立严格的财务审批制度', 3);

-- ----------------------------
-- Table structure for fraud_case_process
-- ----------------------------
DROP TABLE IF EXISTS `fraud_case_process`;
CREATE TABLE `fraud_case_process`  (
  `case_id` bigint(20) NOT NULL,
  `step` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `step_order` int(11) NOT NULL DEFAULT 0,
  INDEX `idx_case_id`(`case_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fraud_case_process
-- ----------------------------
INSERT INTO `fraud_case_process` VALUES (1, '1. 接到自称\"公安局民警\"的电话', 0);
INSERT INTO `fraud_case_process` VALUES (1, '2. 对方声称受害人身份信息被盗用，涉嫌洗钱案件', 1);
INSERT INTO `fraud_case_process` VALUES (1, '3. 要求受害人配合调查，转账验证资金来源', 2);
INSERT INTO `fraud_case_process` VALUES (1, '4. 提供虚假的\"安全账户\"进行转账', 3);
INSERT INTO `fraud_case_process` VALUES (1, '5. 受害人转账后发现被骗', 4);
INSERT INTO `fraud_case_process` VALUES (2, '1. 接到自称购物平台客服的电话', 0);
INSERT INTO `fraud_case_process` VALUES (2, '2. 称商品有质量问题，需要办理退款', 1);
INSERT INTO `fraud_case_process` VALUES (2, '3. 发送虚假退款链接要求填写信息', 2);
INSERT INTO `fraud_case_process` VALUES (2, '4. 受害人在钓鱼网站输入银行卡信息', 3);
INSERT INTO `fraud_case_process` VALUES (2, '5. 银行卡被盗刷', 4);
INSERT INTO `fraud_case_process` VALUES (3, '1. 在微信群中有人推荐投资平台', 0);
INSERT INTO `fraud_case_process` VALUES (3, '2. 声称日收益率可达10%以上', 1);
INSERT INTO `fraud_case_process` VALUES (3, '3. 初期小额投资确实可以提现', 2);
INSERT INTO `fraud_case_process` VALUES (3, '4. 诱导受害人加大投资金额', 3);
INSERT INTO `fraud_case_process` VALUES (3, '5. 大额投资后平台无法提现', 4);
INSERT INTO `fraud_case_process` VALUES (4, '1. 在交友软件认识\"成功人士\"', 0);
INSERT INTO `fraud_case_process` VALUES (4, '2. 对方主动示好，建立恋爱关系', 1);
INSERT INTO `fraud_case_process` VALUES (4, '3. 分享投资心得，声称收益丰厚', 2);
INSERT INTO `fraud_case_process` VALUES (4, '4. 诱导受害人在指定平台投资', 3);
INSERT INTO `fraud_case_process` VALUES (4, '5. 受害人投入积蓄后无法提现', 4);
INSERT INTO `fraud_case_process` VALUES (5, '1. 在网上看到高薪刷单兼职广告', 0);
INSERT INTO `fraud_case_process` VALUES (5, '2. 联系后被要求先完成小额任务', 1);
INSERT INTO `fraud_case_process` VALUES (5, '3. 前几次确实返还本金和佣金', 2);
INSERT INTO `fraud_case_process` VALUES (5, '4. 后续任务要求垫付更多资金', 3);
INSERT INTO `fraud_case_process` VALUES (5, '5. 垫付后客服失联，无法联系', 4);
INSERT INTO `fraud_case_process` VALUES (6, '1. 收到领导微信好友申请', 0);
INSERT INTO `fraud_case_process` VALUES (6, '2. 对方头像和昵称与真实领导一致', 1);
INSERT INTO `fraud_case_process` VALUES (6, '3. 以出差在外、手机没电为由要求代付款', 2);
INSERT INTO `fraud_case_process` VALUES (6, '4. 声称有紧急业务需要转账', 3);
INSERT INTO `fraud_case_process` VALUES (6, '5. 受害人转账后发现被骗', 4);

-- ----------------------------
-- Table structure for fraud_case_tags
-- ----------------------------
DROP TABLE IF EXISTS `fraud_case_tags`;
CREATE TABLE `fraud_case_tags`  (
  `case_id` bigint(20) NOT NULL,
  `tag` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  INDEX `idx_case_id`(`case_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fraud_case_tags
-- ----------------------------
INSERT INTO `fraud_case_tags` VALUES (1, '冒充公检法');
INSERT INTO `fraud_case_tags` VALUES (1, '转账验证');
INSERT INTO `fraud_case_tags` VALUES (2, '网购退款');
INSERT INTO `fraud_case_tags` VALUES (2, '虚假网站');
INSERT INTO `fraud_case_tags` VALUES (3, '投资理财');
INSERT INTO `fraud_case_tags` VALUES (3, '无法提现');
INSERT INTO `fraud_case_tags` VALUES (4, '网络交友');
INSERT INTO `fraud_case_tags` VALUES (4, '感情诈骗');
INSERT INTO `fraud_case_tags` VALUES (4, '投资理财');
INSERT INTO `fraud_case_tags` VALUES (5, '刷单兼职');
INSERT INTO `fraud_case_tags` VALUES (5, '垫付资金');
INSERT INTO `fraud_case_tags` VALUES (6, '冒充领导');
INSERT INTO `fraud_case_tags` VALUES (6, '紧急转账');
INSERT INTO `fraud_case_tags` VALUES (7, '中奖通知');
INSERT INTO `fraud_case_tags` VALUES (7, '缴费领奖');
INSERT INTO `fraud_case_tags` VALUES (8, '医保异常');
INSERT INTO `fraud_case_tags` VALUES (8, '身份验证');
INSERT INTO `fraud_case_tags` VALUES (9, '刷单返利');
INSERT INTO `fraud_case_tags` VALUES (9, '垫付资金');
INSERT INTO `fraud_case_tags` VALUES (10, '网络贷款');
INSERT INTO `fraud_case_tags` VALUES (10, '预付费用');
INSERT INTO `fraud_case_tags` VALUES (11, '股票投资');
INSERT INTO `fraud_case_tags` VALUES (11, '专家指导');
INSERT INTO `fraud_case_tags` VALUES (12, '理财产品');
INSERT INTO `fraud_case_tags` VALUES (12, '高收益');
INSERT INTO `fraud_case_tags` VALUES (13, '网络交友');
INSERT INTO `fraud_case_tags` VALUES (13, '借钱不还');
INSERT INTO `fraud_case_tags` VALUES (14, '打字兼职');
INSERT INTO `fraud_case_tags` VALUES (14, '会员费');
INSERT INTO `fraud_case_tags` VALUES (15, '代理加盟');
INSERT INTO `fraud_case_tags` VALUES (15, '加盟费');

-- ----------------------------
-- Table structure for fraud_cases
-- ----------------------------
DROP TABLE IF EXISTS `fraud_cases`;
CREATE TABLE `fraud_cases`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '案例标题',
  `fraud_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '诈骗类型',
  `type_class` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '类型CSS类名',
  `summary` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '案例摘要',
  `amount` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '被骗金额描述',
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '发生地点',
  `case_date` date NULL DEFAULT NULL COMMENT '案例日期',
  `risk_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'medium',
  `warning` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '特别警示',
  `is_active` tinyint(1) NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_fraud_type`(`fraud_type` ASC) USING BTREE,
  INDEX `idx_risk_level`(`risk_level` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '诈骗案例' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fraud_cases
-- ----------------------------
INSERT INTO `fraud_cases` VALUES (1, '冒充公安局诈骗案', '电信诈骗', 'telecom', '犯罪分子冒充公安局民警，谎称受害人涉嫌洗钱案件，要求配合调查并转账验证资金来源', '被骗金额：15万元', '兰州市城关区', '2024-01-15', 'critical', '此类诈骗手段成熟，受害人往往损失惨重，需要提高警惕', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (2, '网购退款诈骗案', '网络诈骗', 'network', '受害人收到\"客服\"电话，称其购买的商品有质量问题需要退款，诱导其在虚假网站输入银行卡信息', '被骗金额：3.2万元', '兰州市七里河区', '2024-01-12', 'high', '钓鱼网站与真实网站高度相似，需要仔细辨别', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (3, '虚假投资平台诈骗案', '金融诈骗', 'finance', '犯罪分子通过社交软件推荐\"高收益\"投资平台，受害人投入资金后发现无法提现', '被骗金额：8.5万元', '兰州市安宁区', '2024-01-10', 'critical', '此类平台常用小额返利建立信任，然后实施大额诈骗', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (4, '杀猪盘诈骗案', '交友诈骗', 'romance', '犯罪分子通过交友软件与受害人建立恋爱关系，然后诱导投资虚假理财产品', '被骗金额：28万元', '兰州市西固区', '2024-01-08', 'critical', '杀猪盘诈骗周期长，感情投入深，损失往往巨大', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (5, '刷单返利诈骗案', '兼职诈骗', 'parttime', '犯罪分子以高薪兼职为诱饵，要求受害人刷单垫付资金，承诺返还本金和佣金', '被骗金额：1.8万元', '兰州市榆中县', '2024-01-05', 'medium', '刷单诈骗常用小额返利建立信任，然后要求大额垫付', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (6, '冒充领导诈骗案', '冒充身份', 'identity', '犯罪分子冒充单位领导身份，以紧急事务为由要求下属转账', '被骗金额：5.6万元', '兰州市红古区', '2024-01-03', 'high', '骗子往往掌握单位内部信息，冒充更加逼真', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (7, '虚假中奖通知诈骗案', '电信诈骗', 'telecom', '受害人收到短信称中奖，需要缴纳税费才能领取奖金，最终被骗取手续费', '被骗金额：1.8万元', '兰州市榆中县', '2024-01-18', 'high', '此类诈骗利用人们贪便宜心理，要保持理性', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (8, '医保卡异常诈骗案', '电信诈骗', 'telecom', '犯罪分子冒充医保部门工作人员，称受害人医保卡异常，需要验证身份信息', '被骗金额：5.6万元', '兰州市城关区', '2024-01-20', 'critical', '此类诈骗环环相扣，要提高防范意识', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (9, '刷单返利诈骗案2', '网络诈骗', 'network', '受害人被拉入刷单群，初期确实获得返利，后来要求垫付大额资金后无法提现', '被骗金额：4.2万元', '兰州市安宁区', '2024-01-16', 'high', '此类诈骗利用小利建立信任，然后骗取大额资金', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (10, '虚假贷款诈骗案', '网络诈骗', 'network', '受害人在网上申请贷款，被要求先缴纳保证金、解冻费等各种费用', '被骗金额：2.3万元', '兰州市七里河区', '2024-01-14', 'medium', '急需用钱时要保持理性，不要被骗子利用', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (11, '虚假股票群诈骗案', '金融诈骗', 'finance', '受害人被拉入股票交流群，跟随\"专家\"在虚假平台投资，最终无法提现', '被骗金额：12.8万元', '兰州市西固区', '2024-01-11', 'critical', '此类诈骗常用托儿营造盈利假象，要保持警惕', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (12, '虚假理财产品诈骗案', '金融诈骗', 'finance', '犯罪分子冒充银行工作人员推销高收益理财产品，实际是非法集资', '被骗金额：25万元', '兰州市城关区', '2024-01-09', 'critical', '正规银行不会电话推销高收益产品', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (13, '网络交友借钱诈骗案', '交友诈骗', 'romance', '受害人在交友软件认识异性，建立感情后对方以各种理由借钱不还', '被骗金额：6.8万元', '兰州市安宁区', '2024-01-13', 'high', '感情骗子往往长期培养感情后实施诈骗', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (14, '打字员兼职诈骗案', '兼职诈骗', 'parttime', '受害人看到打字员兼职广告，被要求先缴纳会员费才能接任务', '被骗金额：800元', '兰州市榆中县', '2024-01-17', 'medium', '此类诈骗金额虽小但受害人众多', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_cases` VALUES (15, '代理加盟诈骗案', '兼职诈骗', 'parttime', '受害人被骗加盟某品牌代理，缴纳加盟费后发现产品质量差且无法退费', '被骗金额：3.5万元', '兰州市七里河区', '2024-01-19', 'high', '正规代理通常有完善的培训和支持体系', 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');

-- ----------------------------
-- Table structure for fraud_categories
-- ----------------------------
DROP TABLE IF EXISTS `fraud_categories`;
CREATE TABLE `fraud_categories`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分类名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '描述',
  `risk_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'medium' COMMENT '风险等级: critical/high/medium/low',
  `case_count` int(11) NULL DEFAULT 0 COMMENT '案例数量',
  `sort_order` int(11) NULL DEFAULT 0 COMMENT '排序权重',
  `is_active` tinyint(1) NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '诈骗分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fraud_categories
-- ----------------------------
INSERT INTO `fraud_categories` VALUES (1, '电信诈骗', '通过电话、短信等方式实施的诈骗', 'high', 1256, 8, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_categories` VALUES (2, '网络诈骗', '利用互联网平台实施的各类诈骗', 'high', 892, 7, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_categories` VALUES (3, '金融诈骗', '以投资理财为名实施的诈骗活动', 'critical', 678, 6, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_categories` VALUES (4, '兼职诈骗', '以兼职工作为诱饵的诈骗形式', 'medium', 445, 5, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_categories` VALUES (5, '购物诈骗', '在网络购物过程中的诈骗行为', 'medium', 789, 4, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_categories` VALUES (6, '交友诈骗', '以恋爱交友为名实施的诈骗', 'high', 334, 3, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_categories` VALUES (7, '冒充身份', '冒充特定身份实施的诈骗', 'high', 567, 2, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_categories` VALUES (8, '养老诈骗', '专门针对老年人的诈骗活动', 'critical', 234, 1, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');

-- ----------------------------
-- Table structure for fraud_category_keywords
-- ----------------------------
DROP TABLE IF EXISTS `fraud_category_keywords`;
CREATE TABLE `fraud_category_keywords`  (
  `category_id` bigint(20) NOT NULL,
  `keyword` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  INDEX `idx_category_id`(`category_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fraud_category_keywords
-- ----------------------------
INSERT INTO `fraud_category_keywords` VALUES (1, '冒充公检法');
INSERT INTO `fraud_category_keywords` VALUES (1, '中奖通知');
INSERT INTO `fraud_category_keywords` VALUES (1, '退款诈骗');
INSERT INTO `fraud_category_keywords` VALUES (1, '停机通知');
INSERT INTO `fraud_category_keywords` VALUES (2, '刷单返利');
INSERT INTO `fraud_category_keywords` VALUES (2, '虚假购物');
INSERT INTO `fraud_category_keywords` VALUES (2, '钓鱼网站');
INSERT INTO `fraud_category_keywords` VALUES (2, '恶意链接');
INSERT INTO `fraud_category_keywords` VALUES (3, '虚假理财');
INSERT INTO `fraud_category_keywords` VALUES (3, '非法集资');
INSERT INTO `fraud_category_keywords` VALUES (3, '炒股群');
INSERT INTO `fraud_category_keywords` VALUES (3, 'P2P诈骗');
INSERT INTO `fraud_category_keywords` VALUES (4, '刷单兼职');
INSERT INTO `fraud_category_keywords` VALUES (4, '打字员');
INSERT INTO `fraud_category_keywords` VALUES (4, '代理加盟');
INSERT INTO `fraud_category_keywords` VALUES (4, '押金诈骗');
INSERT INTO `fraud_category_keywords` VALUES (5, '低价诱惑');
INSERT INTO `fraud_category_keywords` VALUES (5, '先付款');
INSERT INTO `fraud_category_keywords` VALUES (5, '虚假商品');
INSERT INTO `fraud_category_keywords` VALUES (5, '退款陷阱');
INSERT INTO `fraud_category_keywords` VALUES (6, '杀猪盘');
INSERT INTO `fraud_category_keywords` VALUES (6, '网恋投资');
INSERT INTO `fraud_category_keywords` VALUES (6, '感情诈骗');
INSERT INTO `fraud_category_keywords` VALUES (6, '婚恋陷阱');
INSERT INTO `fraud_category_keywords` VALUES (7, '冒充领导');
INSERT INTO `fraud_category_keywords` VALUES (7, '冒充亲友');
INSERT INTO `fraud_category_keywords` VALUES (7, '冒充客服');
INSERT INTO `fraud_category_keywords` VALUES (7, '身份伪造');
INSERT INTO `fraud_category_keywords` VALUES (8, '养老投资');
INSERT INTO `fraud_category_keywords` VALUES (8, '保健品');
INSERT INTO `fraud_category_keywords` VALUES (8, '免费体检');
INSERT INTO `fraud_category_keywords` VALUES (8, '收藏品');

-- ----------------------------
-- Table structure for fraud_tip_details
-- ----------------------------
DROP TABLE IF EXISTS `fraud_tip_details`;
CREATE TABLE `fraud_tip_details`  (
  `tip_id` bigint(20) NOT NULL,
  `detail` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  INDEX `idx_tip_id`(`tip_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fraud_tip_details
-- ----------------------------
INSERT INTO `fraud_tip_details` VALUES (1, '真实的公检法机关不会通过电话要求转账');
INSERT INTO `fraud_tip_details` VALUES (1, '银行客服不会索要密码和验证码');
INSERT INTO `fraud_tip_details` VALUES (1, '遇到此类电话应立即挂断并拨打官方电话核实');
INSERT INTO `fraud_tip_details` VALUES (1, '记录对方号码并向相关部门举报');
INSERT INTO `fraud_tip_details` VALUES (2, '身份证号、银行卡号属于敏感信息');
INSERT INTO `fraud_tip_details` VALUES (2, '密码、验证码等验证信息绝不外泄');
INSERT INTO `fraud_tip_details` VALUES (2, '社交媒体上避免晒个人信息照片');
INSERT INTO `fraud_tip_details` VALUES (2, '定期检查个人信息是否被泄露');
INSERT INTO `fraud_tip_details` VALUES (3, '正规机构不会要求个人转账验证资金');
INSERT INTO `fraud_tip_details` VALUES (3, '任何投资都存在风险，高收益往往伴随高风险');
INSERT INTO `fraud_tip_details` VALUES (3, '转账前多方核实对方身份和资质');
INSERT INTO `fraud_tip_details` VALUES (3, '保留所有交易记录和聊天截图');
INSERT INTO `fraud_tip_details` VALUES (4, '钓鱼网站外观与正规网站高度相似');
INSERT INTO `fraud_tip_details` VALUES (4, '恶意链接可能窃取手机中的个人信息');
INSERT INTO `fraud_tip_details` VALUES (4, '下载APP要通过官方应用商店');
INSERT INTO `fraud_tip_details` VALUES (4, '开启手机安全软件定期扫描');
INSERT INTO `fraud_tip_details` VALUES (5, '网友身份难以核实，头像可能是盗用');
INSERT INTO `fraud_tip_details` VALUES (5, '感情诈骗周期长，容易降低受害人警惕');
INSERT INTO `fraud_tip_details` VALUES (5, '涉及金钱往来时要格外小心');
INSERT INTO `fraud_tip_details` VALUES (5, '线下见面要选择公共场所');
INSERT INTO `fraud_tip_details` VALUES (6, '价格明显低于市场价的商品要警惕');
INSERT INTO `fraud_tip_details` VALUES (6, '选择有保障的支付方式');
INSERT INTO `fraud_tip_details` VALUES (6, '保留购物凭证和聊天记录');
INSERT INTO `fraud_tip_details` VALUES (6, '收货时仔细检查商品');

-- ----------------------------
-- Table structure for fraud_tip_examples
-- ----------------------------
DROP TABLE IF EXISTS `fraud_tip_examples`;
CREATE TABLE `fraud_tip_examples`  (
  `tip_id` bigint(20) NOT NULL,
  `example` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  INDEX `idx_tip_id`(`tip_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fraud_tip_examples
-- ----------------------------
INSERT INTO `fraud_tip_examples` VALUES (1, '冒充警察称涉嫌洗钱案件');
INSERT INTO `fraud_tip_examples` VALUES (1, '冒充银行客服说卡被盗刷');
INSERT INTO `fraud_tip_examples` VALUES (1, '冒充快递员说包裹有问题');
INSERT INTO `fraud_tip_examples` VALUES (2, '要求提供银行卡密码');
INSERT INTO `fraud_tip_examples` VALUES (2, '索要手机验证码');
INSERT INTO `fraud_tip_examples` VALUES (2, '要求拍摄身份证照片');
INSERT INTO `fraud_tip_examples` VALUES (3, '要求转账验证账户安全');
INSERT INTO `fraud_tip_examples` VALUES (3, '投资返利需要先交保证金');
INSERT INTO `fraud_tip_examples` VALUES (3, '中奖需要先交税费');
INSERT INTO `fraud_tip_examples` VALUES (4, '虚假银行网站链接');
INSERT INTO `fraud_tip_examples` VALUES (4, '恶意购物网站');
INSERT INTO `fraud_tip_examples` VALUES (4, '山寨APP下载链接');
INSERT INTO `fraud_tip_examples` VALUES (5, '网恋对象推荐投资理财');
INSERT INTO `fraud_tip_examples` VALUES (5, '以各种理由借钱');
INSERT INTO `fraud_tip_examples` VALUES (5, '声称遇到紧急情况需要帮助');
INSERT INTO `fraud_tip_examples` VALUES (6, '超低价奢侈品');
INSERT INTO `fraud_tip_examples` VALUES (6, '要求先付款后发货');
INSERT INTO `fraud_tip_examples` VALUES (6, '以次充好的假冒商品');

-- ----------------------------
-- Table structure for fraud_tips
-- ----------------------------
DROP TABLE IF EXISTS `fraud_tips`;
CREATE TABLE `fraud_tips`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '技巧标题',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属分类',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '简要描述',
  `icon` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'emoji图标',
  `risk_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'medium',
  `sort_order` int(11) NULL DEFAULT 0,
  `is_active` tinyint(1) NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '防骗技巧' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fraud_tips
-- ----------------------------
INSERT INTO `fraud_tips` VALUES (1, '不轻信陌生电话', '通讯安全', '接到陌生电话声称是公检法、银行等机构时，要保持冷静，不要轻信对方身份', '📞', 'critical', 1, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_tips` VALUES (2, '不透露个人信息', '信息保护', '不要向陌生人透露身份证号、银行卡号、密码等重要个人信息', '🔒', 'critical', 2, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_tips` VALUES (3, '不转账汇款', '资金安全', '凡是要求转账汇款的都要提高警惕，多方核实后再做决定', '💳', 'critical', 3, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_tips` VALUES (4, '不点击可疑链接', '网络安全', '不要随意点击短信、邮件中的链接，避免手机中毒或信息泄露', '🔗', 'high', 4, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_tips` VALUES (5, '警惕网络交友', '社交防范', '网络交友需谨慎，特别是涉及金钱时要提高警惕', '💬', 'high', 5, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');
INSERT INTO `fraud_tips` VALUES (6, '谨慎网络购物', '购物安全', '网购时选择正规平台，注意商品价格是否异常', '🛍️', 'medium', 6, 1, '2026-05-11 11:31:20', '2026-05-11 11:31:20');

-- ----------------------------
-- Table structure for home_banners
-- ----------------------------
DROP TABLE IF EXISTS `home_banners`;
CREATE TABLE `home_banners`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '轮播图标题',
  `image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '轮播图图片URL',
  `link_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '点击跳转链接',
  `status` enum('ACTIVE','INACTIVE') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE-启用，INACTIVE-禁用',
  `sort_order` int(11) NULL DEFAULT 0 COMMENT '排序权重，数值越大越靠前',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_sort_order`(`sort_order`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '首页轮播图表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of home_banners
-- ----------------------------
INSERT INTO `home_banners` VALUES (1, '美丽乡村风光', '/images/banners/crop.jpg', '/pages/services/town-culture/town-culture', 'ACTIVE', 80, '2025-10-17 09:26:48', '2025-10-17 09:57:32');
INSERT INTO `home_banners` VALUES (2, '智慧城市服务平台', '/images/banners/2026-05/1fabc623430f4f4390549952bc67e326.jpg', '/pages/services/services', 'ACTIVE', 100, '2025-10-17 09:28:41', '2026-05-12 09:47:32');
INSERT INTO `home_banners` VALUES (3, '便民服务大厅', '/images/banners/lake.jpg', '/pages/services/services', 'ACTIVE', 90, '2025-10-17 09:30:56', '2025-10-17 09:57:42');
INSERT INTO `home_banners` VALUES (4, '数字化政务服务', '/images/banners/gym.jpg', '/pages/services/services', 'ACTIVE', 70, '2025-10-17 09:39:56', '2025-10-17 09:57:44');
INSERT INTO `home_banners` VALUES (5, '绿色生态发展', '/images/banners/square.jpg', '/pages/services/town-culture/town-culture', 'ACTIVE', 60, '2025-10-17 09:41:32', '2025-10-17 09:57:53');
INSERT INTO `home_banners` VALUES (6, '著名旅游景点', '/images/banners/temple.jpg', '/pages/services/town-culture/town-culture', 'ACTIVE', 50, '2025-10-17 09:42:45', '2025-10-17 09:58:03');

-- ----------------------------
-- Table structure for housekeeping_bookings
-- ----------------------------
DROP TABLE IF EXISTS `housekeeping_bookings`;
CREATE TABLE `housekeeping_bookings`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `company_id` bigint(20) NOT NULL COMMENT '公司ID',
  `service_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '服务类型',
  `service_date` date NOT NULL COMMENT '服务日期',
  `service_time` time NOT NULL COMMENT '服务时间',
  `duration` int(11) NOT NULL COMMENT '服务时长（小时）',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '联系电话',
  `service_address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '服务地址',
  `special_requirements` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '特殊要求',
  `estimated_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '预估价格',
  `actual_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '实际价格',
  `status` enum('PENDING','CONFIRMED','IN_SERVICE','COMPLETED','CANCELLED') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'PENDING' COMMENT '预约状态',
  `confirm_time` datetime NULL DEFAULT NULL COMMENT '确认时间',
  `start_time` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `cancel_time` datetime NULL DEFAULT NULL COMMENT '取消时间',
  `cancel_reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '取消原因',
  `staff_id` bigint(20) NULL DEFAULT NULL COMMENT '服务人员ID',
  `staff_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '服务人员姓名',
  `staff_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '服务人员电话',
  `rating` decimal(3, 1) NULL DEFAULT NULL COMMENT '服务评分',
  `feedback` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '服务反馈',
  `payment_status` enum('UNPAID','PAID','REFUNDED') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'UNPAID' COMMENT '支付状态',
  `payment_time` datetime NULL DEFAULT NULL COMMENT '支付时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `booking_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `hourly_rate` decimal(8, 2) NULL DEFAULT NULL,
  `material_fee` decimal(10, 2) NULL DEFAULT NULL,
  `service_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `service_fee` decimal(10, 2) NULL DEFAULT NULL,
  `total_fee` decimal(10, 2) NULL DEFAULT NULL,
  `urgent` bit(1) NULL DEFAULT NULL,
  `urgent_fee` decimal(10, 2) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_ound0y8k455gcwog9j81vo1q9`(`booking_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_company_id`(`company_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_service_date`(`service_date`) USING BTREE,
  INDEX `idx_payment_status`(`payment_status`) USING BTREE,
  INDEX `FKd8d3mggvf0i48xeihaxfthkdc`(`staff_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '家政服务预约表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of housekeeping_bookings
-- ----------------------------
INSERT INTO `housekeeping_bookings` VALUES (13, 34, 1, '管道疏通', '2026-05-14', '18:00:00', 2, '森女士', '19811112222', '璃月港33号', '', 150.00, NULL, 'CONFIRMED', '2026-05-14 09:14:31', NULL, NULL, NULL, NULL, 1, '慧慧', '18965425876', NULL, NULL, 'UNPAID', NULL, '2026-05-13 17:36:55', '2026-05-14 09:14:31', 'HK20260513173654412', 50.00, 30.00, NULL, 120.00, 150.00, b'0', 0.00);

-- ----------------------------
-- Table structure for housekeeping_categories
-- ----------------------------
DROP TABLE IF EXISTS `housekeeping_categories`;
CREATE TABLE `housekeeping_categories`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `base_price` decimal(8, 2) NULL DEFAULT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `icon` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `sort_order` int(11) NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `updated_at` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of housekeeping_categories
-- ----------------------------
INSERT INTO `housekeeping_categories` VALUES (1, 50.00, '2026-05-14 09:02:43.000000', '家庭日常保洁、深度清洁服务', '🧹', '保洁', 100, 'ACTIVE', 'hour', '2026-05-14 09:02:43.000000');
INSERT INTO `housekeeping_categories` VALUES (2, 200.00, '2026-05-14 09:02:43.000000', '专业月子护理、新生儿照护', '👶', '月嫂', 90, 'ACTIVE', 'hour', '2026-05-14 09:02:43.000000');
INSERT INTO `housekeeping_categories` VALUES (3, 130.00, '2026-05-14 09:02:43.000000', '婴幼儿日常照护、早教陪伴', '🍼', '育儿嫂', 80, 'ACTIVE', 'hour', '2026-05-14 09:02:43.000000');
INSERT INTO `housekeeping_categories` VALUES (4, 80.00, '2026-05-14 09:02:43.000000', '老人日常照护、康复护理', '🏥', '养老护理', 70, 'ACTIVE', 'hour', '2026-05-14 09:02:43.000000');
INSERT INTO `housekeeping_categories` VALUES (5, 100.00, '2026-05-14 09:02:43.000000', '空调、冰箱、洗衣机等家电维修', '🔧', '家电维修', 60, 'ACTIVE', 'time', '2026-05-14 09:02:43.000000');
INSERT INTO `housekeeping_categories` VALUES (6, 150.00, '2026-05-14 09:02:43.000000', '下水道、马桶、水管疏通维修', '🚿', '管道疏通', 50, 'ACTIVE', 'time', '2026-05-14 09:02:43.000000');

-- ----------------------------
-- Table structure for housekeeping_companies
-- ----------------------------
DROP TABLE IF EXISTS `housekeeping_companies`;
CREATE TABLE `housekeeping_companies`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '公司ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公司名称',
  `logo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司logo',
  `contact_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '联系人',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '联系电话',
  `work_time` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '工作时间',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公司地址',
  `rating` decimal(3, 1) NULL DEFAULT 0.0 COMMENT '评分',
  `order_count` int(11) NULL DEFAULT 0 COMMENT '订单数量',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '公司描述',
  `license_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '营业执照号',
  `established_date` date NULL DEFAULT NULL COMMENT '成立日期',
  `staff_count` int(11) NULL DEFAULT 0 COMMENT '员工数量',
  `latitude` decimal(10, 8) NULL DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(11, 8) NULL DEFAULT NULL COMMENT '经度',
  `status` enum('ACTIVE','INACTIVE','SUSPENDED') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'ACTIVE' COMMENT '状态',
  `verified` tinyint(1) NULL DEFAULT 0 COMMENT '是否已认证',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `advance_booking_days` int(11) NULL DEFAULT NULL,
  `business_hours` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `hourly_rate` decimal(8, 2) NULL DEFAULT NULL,
  `min_service_hours` int(11) NULL DEFAULT NULL,
  `service_areas` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_verified`(`verified`) USING BTREE,
  INDEX `idx_rating`(`rating`) USING BTREE,
  INDEX `idx_location`(`latitude`, `longitude`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '家政公司表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of housekeeping_companies
-- ----------------------------
INSERT INTO `housekeeping_companies` VALUES (1, '阳光家政', NULL, '王经理', '13812345678', '周一至周日 8:00-20:00', '兰州市城关区智慧城市小区东门200米', 4.8, 2568, '专业提供家庭保洁、月嫂、育儿嫂等多种家政服务', NULL, NULL, 500, NULL, NULL, 'ACTIVE', 1, '2025-08-28 15:18:31', '2025-10-21 16:40:11', 10, NULL, 130.00, NULL, NULL);
INSERT INTO `housekeeping_companies` VALUES (2, '家和万事兴家政', NULL, '李经理', '13987654321', '周一至周六 8:30-19:30', '兰州市城关区智慧城市商业广场B座302室', 4.6, 1897, '提供全方位家政服务，专注于高品质家庭服务', NULL, NULL, 30, NULL, NULL, 'ACTIVE', 1, '2025-08-28 15:18:31', '2025-10-21 16:40:16', 7, NULL, 90.00, NULL, NULL);
INSERT INTO `housekeeping_companies` VALUES (3, '温馨家政服务', NULL, '赵经理', '13765432109', '周一至周日 7:30-21:00', '兰州市七里河区民主西路88号', 4.5, 1234, '十年品牌，专业可靠的家政服务提供商', NULL, NULL, 100, NULL, NULL, 'ACTIVE', 1, '2025-08-28 15:18:31', '2025-10-21 16:39:51', 10, NULL, 110.00, NULL, NULL);
INSERT INTO `housekeeping_companies` VALUES (4, '幸福安康家政服务', NULL, '张经理', '13369329647', '周一至周日 8:00-21:00', '兰州市城关区雁滩路金雁花园', 5.0, 2540, '提供高端大气上档次的专业服务，每一位工作人员都经过严格的培训，保证专业可靠', NULL, NULL, 80, NULL, NULL, 'ACTIVE', 1, '2025-10-21 14:00:39', '2025-10-21 16:40:25', 7, NULL, 120.00, NULL, NULL);

-- ----------------------------
-- Table structure for housekeeping_service_areas
-- ----------------------------
DROP TABLE IF EXISTS `housekeeping_service_areas`;
CREATE TABLE `housekeeping_service_areas`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `area_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `area_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `company_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `delivery_time` int(11) NULL DEFAULT NULL,
  `extra_fee` decimal(8, 2) NULL DEFAULT NULL,
  `min_order_amount` decimal(10, 2) NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of housekeeping_service_areas
-- ----------------------------

-- ----------------------------
-- Table structure for housekeeping_staff
-- ----------------------------
DROP TABLE IF EXISTS `housekeeping_staff`;
CREATE TABLE `housekeeping_staff`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `age` int(11) NULL DEFAULT NULL,
  `available_hours` json NULL,
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `background_check` bit(1) NULL DEFAULT NULL,
  `certifications` json NULL,
  `company_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `experience_years` int(11) NULL DEFAULT NULL,
  `gender` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `health_certificate` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `hourly_rate` decimal(8, 2) NULL DEFAULT NULL,
  `id_card` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `introduction` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `rating` decimal(3, 1) NULL DEFAULT NULL,
  `service_count` int(11) NULL DEFAULT NULL,
  `specialties` json NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `updated_at` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of housekeeping_staff
-- ----------------------------
INSERT INTO `housekeeping_staff` VALUES (1, 43, '{\"monday\": [\"08:00-18:00\"], \"tuesday\": [\"08:00-18:00\"], \"wednesday\": [\"08:00-18:00\"]}', NULL, b'1', '[\"保洁员证书\", \"健康证\"]', 4, '2025-10-21 14:53:25.000000', 6, 'FEMALE', 'HC202401001', 50.00, NULL, '经验丰富的保洁阿姨，工作认真负责，擅长各类家居清洁。', '慧慧', '18965425876', 4.9, 70, '[\"家庭保洁\", \"深度清洁\", \"厨房清洁\"]', 'ACTIVE', NULL);

-- ----------------------------
-- Table structure for institution_features
-- ----------------------------
DROP TABLE IF EXISTS `institution_features`;
CREATE TABLE `institution_features`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `institution_id` bigint(20) NOT NULL COMMENT '机构ID',
  `feature` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '特色服务',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKhdt1frl3gnv7rs6ruun9c1k97`(`institution_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '机构特色表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of institution_features
-- ----------------------------
INSERT INTO `institution_features` VALUES (1, 1, '24小时医护服务');
INSERT INTO `institution_features` VALUES (2, 1, '营养配餐');
INSERT INTO `institution_features` VALUES (3, 1, '康复理疗');
INSERT INTO `institution_features` VALUES (4, 1, '文娱活动');
INSERT INTO `institution_features` VALUES (5, 2, '专业医疗团队');
INSERT INTO `institution_features` VALUES (6, 2, '康复训练');
INSERT INTO `institution_features` VALUES (7, 2, '心理疏导');
INSERT INTO `institution_features` VALUES (8, 2, '家属探视');
INSERT INTO `institution_features` VALUES (9, 3, '社区融入');
INSERT INTO `institution_features` VALUES (10, 3, '日间照料');
INSERT INTO `institution_features` VALUES (11, 3, '文化娱乐');
INSERT INTO `institution_features` VALUES (12, 3, '健康管理');

-- ----------------------------
-- Table structure for institution_images
-- ----------------------------
DROP TABLE IF EXISTS `institution_images`;
CREATE TABLE `institution_images`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `institution_id` bigint(20) NOT NULL COMMENT '机构ID',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '图片URL',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FK6e2as9f9ur4bbwhuqewrlegew`(`institution_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '机构图片表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of institution_images
-- ----------------------------
INSERT INTO `institution_images` VALUES (1, 1, '/images/institutions/yangguang1.jpg');
INSERT INTO `institution_images` VALUES (2, 1, '/images/institutions/yangguang2.jpg');
INSERT INTO `institution_images` VALUES (3, 2, '/images/institutions/kangning1.jpg');
INSERT INTO `institution_images` VALUES (4, 2, '/images/institutions/kangning2.jpg');
INSERT INTO `institution_images` VALUES (5, 3, '/images/institutions/xingfu1.jpg');
INSERT INTO `institution_images` VALUES (6, 3, '/images/institutions/xingfu2.jpg');

-- ----------------------------
-- Table structure for insurance_claim_materials
-- ----------------------------
DROP TABLE IF EXISTS `insurance_claim_materials`;
CREATE TABLE `insurance_claim_materials`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `material_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `uploaded_at` datetime(6) NULL DEFAULT NULL,
  `url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `claim_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FKh2nobfx0o1s0lqm8ghd19bqmy`(`claim_id` ASC) USING BTREE,
  CONSTRAINT `FKh2nobfx0o1s0lqm8ghd19bqmy` FOREIGN KEY (`claim_id`) REFERENCES `insurance_claims` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of insurance_claim_materials
-- ----------------------------

-- ----------------------------
-- Table structure for insurance_claims
-- ----------------------------
DROP TABLE IF EXISTS `insurance_claims`;
CREATE TABLE `insurance_claims`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `audit_notes` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `claim_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `claim_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `incident_date` date NOT NULL,
  `incident_location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `loss_amount_estimated` double NULL DEFAULT NULL,
  `loss_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `payout_amount` double NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `updated_at` datetime(6) NULL DEFAULT NULL,
  `policy_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_att98jna0sq2sqxhq1v4hpuk5`(`claim_number` ASC) USING BTREE,
  INDEX `FKn5jm1gttxcoq6q0tkenx6h7m2`(`policy_id` ASC) USING BTREE,
  CONSTRAINT `FKn5jm1gttxcoq6q0tkenx6h7m2` FOREIGN KEY (`policy_id`) REFERENCES `insurance_policies` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of insurance_claims
-- ----------------------------

-- ----------------------------
-- Table structure for insurance_payments
-- ----------------------------
DROP TABLE IF EXISTS `insurance_payments`;
CREATE TABLE `insurance_payments`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `amount` double NOT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `method` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `paid_at` datetime(6) NULL DEFAULT NULL,
  `payment_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `updated_at` datetime(6) NULL DEFAULT NULL,
  `policy_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_k4mdjfpphg6v09clw8opwvcgw`(`payment_number` ASC) USING BTREE,
  INDEX `FK9ma32pwod333mxf2kgrk52iin`(`policy_id` ASC) USING BTREE,
  CONSTRAINT `FK9ma32pwod333mxf2kgrk52iin` FOREIGN KEY (`policy_id`) REFERENCES `insurance_policies` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of insurance_payments
-- ----------------------------

-- ----------------------------
-- Table structure for insurance_policies
-- ----------------------------
DROP TABLE IF EXISTS `insurance_policies`;
CREATE TABLE `insurance_policies`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `area_size` double NULL DEFAULT NULL,
  `claim_count` int(11) NULL DEFAULT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `end_date` date NOT NULL,
  `farm_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `id_card` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `insured_items` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `insured_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `livestock_count` int(11) NULL DEFAULT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `policy_number` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `premium` double NOT NULL,
  `purchase_channel` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `start_date` date NOT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `sum_assured` double NOT NULL,
  `updated_at` datetime(6) NULL DEFAULT NULL,
  `product_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_kpdyx9mht1xle4gwqqrfcuduq`(`policy_number` ASC) USING BTREE,
  INDEX `FKhssw12it2njue2iwepukiaqyc`(`product_id` ASC) USING BTREE,
  CONSTRAINT `FKhssw12it2njue2iwepukiaqyc` FOREIGN KEY (`product_id`) REFERENCES `insurance_products` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of insurance_policies
-- ----------------------------
INSERT INTO `insurance_policies` VALUES (1, '用户地址', 10, 0, '2025-10-13 17:30:37.168402', '2026-10-13', '农业种植', NULL, NULL, '小圆', NULL, '13369329647', 'NY2025101337146', 1750, 'ONLINE', '2025-10-13', 'ACTIVE', 50000, '2025-10-13 17:30:37.168402', 1, 5);
INSERT INTO `insurance_policies` VALUES (2, '用户地址', 10, 0, '2025-10-14 09:40:39.985446', '2026-10-14', '农业种植', NULL, NULL, '小圆', NULL, '13369329647', 'NY2025101439963', 1750, 'ONLINE', '2025-10-14', 'ACTIVE', 50000, '2025-10-14 09:40:39.985446', 1, 5);
INSERT INTO `insurance_policies` VALUES (3, '用户地址', 20, 0, '2025-10-14 13:32:14.697068', '2026-10-14', '农业种植', NULL, NULL, '小圆', NULL, '19219313941', 'NY2025101434670', 5000, 'ONLINE', '2025-10-14', 'ACTIVE', 100000, '2025-10-14 13:32:14.697068', 4, 5);

-- ----------------------------
-- Table structure for insurance_products
-- ----------------------------
DROP TABLE IF EXISTS `insurance_products`;
CREATE TABLE `insurance_products`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `category` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `coverage_amount_max` double NULL DEFAULT NULL,
  `coverage_amount_min` double NULL DEFAULT NULL,
  `coverage_items` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `insurer` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `premium_calc_method` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `premium_rate` double NULL DEFAULT NULL,
  `short_desc` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `sort_order` int(11) NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `term_months` int(11) NULL DEFAULT NULL,
  `unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `updated_at` datetime(6) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_roo37oc3a2eyytixqlejwxfui`(`code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of insurance_products
-- ----------------------------
INSERT INTO `insurance_products` VALUES (1, 'CROP', 'CROP_001', 100000, 1000, '[\"自然灾害\", \"病虫害\", \"意外事故\"]', '2025-10-13 17:22:32.000000', '保障农作物因自然灾害、病虫害造成的损失，涵盖旱灾、洪涝、风灾、雹灾、冻灾等，以及主要病虫害导致的减产。', NULL, NULL, '中国人民财产保险股份有限公司', '种植业保险', 'PERCENTAGE', 3.5, '保障农作物因自然灾害造成的损失', 1, 'ACTIVE', 12, '亩', '2025-10-13 17:22:20.000000');
INSERT INTO `insurance_products` VALUES (2, 'EQUIPMENT', 'EQUIPMENT_001', 500000, 5000, '[\"火灾爆炸\", \"碰撞倾覆\", \"自然灾害\", \"盗抢\"]', '2025-10-14 09:18:18.000000', '保障农业机械设备因火灾、爆炸、碰撞、倾覆等意外事故造成的损失，以及因自然灾害导致的设备损坏。', NULL, NULL, '中华联合财产保险股份有限公司', '农机具保险', 'PERCENTAGE', 2.8, '保障农业机械设备损失', 3, 'ACTIVE', 12, '台', '2025-10-14 09:20:17.000000');
INSERT INTO `insurance_products` VALUES (3, 'LIVESTOCK', 'LIVESTOCK_001', 50000, 500, '[\"疫病\", \"自然灾害\", \"意外死亡\"]', '2025-10-14 09:24:43.000000', '保障畜禽养殖因疫病、自然灾害造成的损失，涵盖禽流感、非洲猪瘟等重大疫病，以及因自然灾害导致的畜禽死亡。', NULL, NULL, '中国人民财产保险股份有限公司', '养殖业保险', 'PER_HEAD', 4, '保障畜禽养殖因疫病造成的损失', 2, 'ACTIVE', 12, '头', '2025-10-14 09:25:27.000000');
INSERT INTO `insurance_products` VALUES (4, 'COMPREHENSIVE', 'COMPREHENSIVE_001', 1000000, 10000, '[\"种植风险\", \"养殖风险\", \"设备风险\", \"收入损失\"]', '2025-10-14 09:35:51.000000', '综合保障种植业、养殖业、农机具等多种农业风险，提供一站式保险服务，降低农业生产综合风险。', NULL, NULL, '太平洋财产保险股份有限公司', '综合农业保险', 'PERCENTAGE', 5, '全方位农业风险保障', 4, 'ACTIVE', 12, '份', '2025-10-14 09:39:09.000000');

-- ----------------------------
-- Table structure for job_applications
-- ----------------------------
DROP TABLE IF EXISTS `job_applications`;
CREATE TABLE `job_applications`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `apply_time` datetime(6) NULL DEFAULT NULL,
  `company` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `feedback` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `hr_contact` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `job_id` bigint(20) NOT NULL,
  `job_title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `job_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `salary` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `status_text` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `updated_at` datetime(6) NULL DEFAULT NULL,
  `user_id` bigint(20) NOT NULL,
  `applicant_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `applicant_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `applicant_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `application_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `applied_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `hr_feedback` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `interview_location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `interview_notes` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `interview_time` datetime(6) NULL DEFAULT NULL,
  `interviewed_at` datetime(6) NULL DEFAULT NULL,
  `offer_salary` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `offer_time` datetime(6) NULL DEFAULT NULL,
  `processed_at` datetime(6) NULL DEFAULT NULL,
  `reject_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `resume_file_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `resume_file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `resume_file_size` bigint(20) NULL DEFAULT NULL,
  `resume_file_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `reviewed_at` datetime(6) NULL DEFAULT NULL,
  `self_introduction` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `withdraw_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `review_time` datetime(6) NULL DEFAULT NULL,
  `reviewer_notes` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `introduction` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_dyyyx9sfw0jbx4ibg5lvylgjw`(`application_no` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of job_applications
-- ----------------------------
INSERT INTO `job_applications` VALUES (1, NULL, '321上链接', '2026-05-11 10:56:22.275000', NULL, NULL, 18, '新媒体运营', NULL, NULL, 'PENDING', NULL, '2026-05-11 10:56:22.275000', 34, 'fsd@163.com', '发达', '18509420423', 'JA202605111056225275', '2026-05-11 10:56:22', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '0DdGeUsQl9IN9e1fb4c5cc14884b913d0c93e1288e2e.pdf', 'resumes/ca58165154fa41c2a988e6bd07490c59.pdf', 588239, NULL, NULL, NULL, NULL, NULL, NULL, '');

-- ----------------------------
-- Table structure for job_benefits
-- ----------------------------
DROP TABLE IF EXISTS `job_benefits`;
CREATE TABLE `job_benefits`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) NOT NULL COMMENT '职位ID',
  `benefit` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '福利待遇',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FK6ylwua7ee9du3mucu37bxj7rn`(`job_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '职位福利表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of job_benefits
-- ----------------------------
INSERT INTO `job_benefits` VALUES (1, 1, '五险一金');
INSERT INTO `job_benefits` VALUES (2, 1, '年终奖金');
INSERT INTO `job_benefits` VALUES (3, 1, '带薪年假');
INSERT INTO `job_benefits` VALUES (4, 1, '技能培训');
INSERT INTO `job_benefits` VALUES (5, 2, '底薪+提成');
INSERT INTO `job_benefits` VALUES (6, 2, '业绩奖金');
INSERT INTO `job_benefits` VALUES (7, 2, '团队旅游');
INSERT INTO `job_benefits` VALUES (8, 2, '弹性工作');
INSERT INTO `job_benefits` VALUES (9, 3, '包工作餐');
INSERT INTO `job_benefits` VALUES (10, 3, '节日福利');
INSERT INTO `job_benefits` VALUES (11, 3, '工作时间灵活');
INSERT INTO `job_benefits` VALUES (12, 4, '六险一金');
INSERT INTO `job_benefits` VALUES (13, 4, '股票期权');
INSERT INTO `job_benefits` VALUES (14, 4, '免费健身');
INSERT INTO `job_benefits` VALUES (15, 4, '技术培训');
INSERT INTO `job_benefits` VALUES (16, 5, '五险一金');
INSERT INTO `job_benefits` VALUES (17, 5, '项目奖金');
INSERT INTO `job_benefits` VALUES (18, 5, '培训机会');
INSERT INTO `job_benefits` VALUES (19, 5, '职业发展');

-- ----------------------------
-- Table structure for job_requirements
-- ----------------------------
DROP TABLE IF EXISTS `job_requirements`;
CREATE TABLE `job_requirements`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) NOT NULL COMMENT '职位ID',
  `requirement` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '职位要求',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FK7r2g9tfl2kx7bbotvjc55ms3l`(`job_id`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '职位要求表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of job_requirements
-- ----------------------------
INSERT INTO `job_requirements` VALUES (1, 1, '熟练掌握HTML、CSS、JavaScript');
INSERT INTO `job_requirements` VALUES (2, 1, '熟悉Vue.js或React框架');
INSERT INTO `job_requirements` VALUES (3, 1, '有移动端开发经验优先');
INSERT INTO `job_requirements` VALUES (4, 2, '具备良好的沟通能力');
INSERT INTO `job_requirements` VALUES (5, 2, '有销售经验者优先');
INSERT INTO `job_requirements` VALUES (6, 2, '能承受一定工作压力');
INSERT INTO `job_requirements` VALUES (7, 3, '服务态度好');
INSERT INTO `job_requirements` VALUES (8, 3, '工作认真负责');
INSERT INTO `job_requirements` VALUES (9, 3, '有餐饮服务经验优先');
INSERT INTO `job_requirements` VALUES (10, 4, '精通Java编程语言');
INSERT INTO `job_requirements` VALUES (11, 4, '熟悉Spring Boot框架');
INSERT INTO `job_requirements` VALUES (12, 4, '有微服务开发经验');
INSERT INTO `job_requirements` VALUES (13, 5, '熟悉市场营销理论');
INSERT INTO `job_requirements` VALUES (14, 5, '有活动策划经验');
INSERT INTO `job_requirements` VALUES (15, 5, '具备创新思维');

-- ----------------------------
-- Table structure for login_logs
-- ----------------------------
DROP TABLE IF EXISTS `login_logs`;
CREATE TABLE `login_logs`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `device` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `failure_reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `login_duration` bigint(20) NULL DEFAULT NULL,
  `login_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `login_status` int(11) NULL DEFAULT NULL,
  `login_time` datetime(6) NULL DEFAULT NULL,
  `login_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `logout_time` datetime(6) NULL DEFAULT NULL,
  `logout_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `openid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `platform` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `session_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `user_agent` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `user_id` bigint(20) NULL DEFAULT NULL,
  `version` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of login_logs
-- ----------------------------
INSERT INTO `login_logs` VALUES (2, '2025-08-29 13:30:56.976283', 'Windows', NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 1, '2025-08-29 13:30:56.987253', 'PHONE', NULL, NULL, '13900139001', 'web', 'a1b56f290c2348ec80ca5fb7d6e29bdf', 'Mozilla/5.0 (Windows NT; Windows NT 10.0; zh-CN) WindowsPowerShell/5.1.19041.2673', 4, NULL);
INSERT INTO `login_logs` VALUES (3, '2025-08-29 13:40:18.083907', 'iOS', NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 1, '2025-08-29 13:40:18.083907', 'PHONE', NULL, NULL, '13369329647', 'miniprogram', '23620859b4d64e34b4366fa14c5efd3c', 'Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/1.06.2412050 MicroMessenger/8.0.5 Language/zh_CN webview/', 5, NULL);
INSERT INTO `login_logs` VALUES (4, '2025-08-29 13:40:24.185436', 'iOS', NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 1, '2025-08-29 13:40:24.185436', 'PHONE', NULL, NULL, '13369329647', 'miniprogram', 'a87b7d4cc87645ff820e3397fd4474e4', 'Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/1.06.2412050 MicroMessenger/8.0.5 Language/zh_CN webview/', 5, NULL);
INSERT INTO `login_logs` VALUES (5, '2025-08-29 13:40:30.155984', 'iOS', NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 1, '2025-08-29 13:40:30.155984', 'PHONE', NULL, NULL, '13369329647', 'miniprogram', '3fe6f08ee4a14cef9d0ca70e7696cec3', 'Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/1.06.2412050 MicroMessenger/8.0.5 Language/zh_CN webview/', 5, NULL);
INSERT INTO `login_logs` VALUES (6, '2025-08-29 13:40:37.269220', 'iOS', NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 1, '2025-08-29 13:40:37.269220', 'PHONE', NULL, NULL, '13369329647', 'miniprogram', '6cce25e4a69c4306b13f5ede2544c21e', 'Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/1.06.2412050 MicroMessenger/8.0.5 Language/zh_CN webview/', 5, NULL);
INSERT INTO `login_logs` VALUES (7, '2025-08-29 13:40:43.132887', 'iOS', NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 1, '2025-08-29 13:40:43.133885', 'PHONE', NULL, NULL, '13369329647', 'miniprogram', '6eef306cc3df49228ba00fa76b037a45', 'Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/1.06.2412050 MicroMessenger/8.0.5 Language/zh_CN webview/', 5, NULL);
INSERT INTO `login_logs` VALUES (8, '2025-08-29 13:47:52.289970', 'Windows', NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 1, '2025-08-29 13:47:52.304931', 'PHONE', NULL, NULL, '13369329647', 'web', '70761e4f6e6045b29fc1617a73178a87', 'Mozilla/5.0 (Windows NT; Windows NT 10.0; zh-CN) WindowsPowerShell/5.1.19041.2673', 5, NULL);
INSERT INTO `login_logs` VALUES (9, '2025-08-29 13:49:18.249622', 'iOS', NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 1, '2025-08-29 13:49:18.250618', 'PHONE', NULL, NULL, '13369329647', 'miniprogram', '791de7c5df714ec0be323e77f40a1f0f', 'Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/1.06.2412050 MicroMessenger/8.0.5 Language/zh_CN webview/', 5, NULL);
INSERT INTO `login_logs` VALUES (10, '2025-08-29 13:49:53.030064', 'iOS', NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 1, '2025-08-29 13:49:53.031062', 'PHONE', NULL, NULL, '13369329647', 'miniprogram', '9afa651d055e4ea0ac2ce84e488d5c05', 'Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.0 Mobile/15E148 Safari/604.1 wechatdevtools/1.06.2412050 MicroMessenger/8.0.5 Language/zh_CN webview/', 5, NULL);

-- ----------------------------
-- Table structure for news
-- ----------------------------
DROP TABLE IF EXISTS `news`;
CREATE TABLE `news`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `author` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `comment_count` int(11) NULL DEFAULT NULL,
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `important` bit(1) NULL DEFAULT NULL,
  `like_count` int(11) NULL DEFAULT NULL,
  `publish_time` datetime(6) NULL DEFAULT NULL,
  `source` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `summary` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `updated_at` datetime(6) NULL DEFAULT NULL,
  `view_count` int(11) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of news
-- ----------------------------
INSERT INTO `news` VALUES (1, NULL, '数字化建设', NULL, '安定区数字化政务服务大厅经过6个月的筹备建设，今日正式启用。该项目总投资800万元，建筑面积1500平方米，是安定区推进数字政府建设的重要举措。\n\n一、一窗综合受理\n设置综合窗口12个，打破部门壁垒，实现\"一窗受理、集成服务\"。\n\n二、全程网上办理\n建设统一的政务服务平台，90%以上的政务服务事项实现网上可办。\n\n三、智能化服务设施\n配备智能叫号系统、自助服务终端、电子签名设备等先进设施，提供24小时自助服务。\n\n启用首日，共办理各类业务126件，办事效率提升60%以上，市民满意度达98%。', NULL, NULL, b'1', NULL, '2024-01-15 10:30:00.000000', '安定区政府办', 'PUBLISHED', '安定区数字化政务服务大厅正式启用，实现\"一窗受理、一网通办\"，市民办事效率大幅提升...', '安定区数字化政务服务大厅正式启用', NULL, 1251);
INSERT INTO `news` VALUES (2, NULL, '政策公告', NULL, '为深入贯彻落实国家和省市关于支持中小企业发展的决策部署，安定区政府研究制定了《安定区支持中小企业发展十条措施》。\n\n一、税收减免政策\n对符合条件的小微企业，按规定减免企业所得税。\n\n二、融资担保支持\n设立中小企业融资担保基金，担保费率不超过1%，单户担保金额最高500万元。\n\n三、创业扶持政策\n对首次创业的个人和小微企业，给予一次性创业补贴5000元。\n\n这些措施的出台将有力促进安定区中小企业健康发展，预计可惠及企业500余家。', NULL, NULL, b'0', NULL, '2024-01-14 16:20:00.000000', '安定区发改局', 'PUBLISHED', '安定区政府出台支持中小企业发展十条措施，从税收减免、融资担保、创业扶持等方面助力企业发展...', '安定区出台支持中小企业发展十条措施', NULL, 980);
INSERT INTO `news` VALUES (3, NULL, '本地新闻', NULL, '永定西路智慧交通改造工程历时4个月，今日全面完工并投入使用。该工程总投资1200万元，是安定区建设智慧城市的重要组成部分。\n\n一、智能信号灯系统\n新增智能信号灯12处，采用AI智能控制技术，能够根据车流量自动调节红绿灯时长。\n\n二、交通监控网络\n安装高清监控摄像头28个，实现永定西路全路段监控覆盖。\n\n经过一周的试运行，永定西路通行效率提升30%，平均车速提高25%，交通事故降低40%。', NULL, NULL, b'0', NULL, '2024-01-13 14:15:00.000000', '安定区交通局', 'PUBLISHED', '永定西路智慧交通改造工程全面完工，新增智能信号灯12处，有效提升通行效率30%...', '永定西路智慧交通改造工程完工', NULL, 1580);
INSERT INTO `news` VALUES (4, NULL, '民生服务', NULL, '为进一步提升为民服务水平，安定区对民生服务热线12345进行全面升级优化，投资200万元建设新的呼叫中心，实现24小时不间断服务。\n\n一、服务功能拓展\n新增政策咨询、投诉建议、便民查询、应急处置四大服务模块。\n\n二、智能化系统建设\n引入智能语音识别系统，实现自动分类转接。\n\n升级后日均接听电话200余次，群众满意度达到97.5%。', NULL, NULL, b'0', NULL, '2024-01-12 09:45:00.000000', '安定区民政局', 'PUBLISHED', '安定区民生服务热线12345升级优化，实现24小时在线服务，为群众提供政策咨询、投诉建议等便民服务...', '安定区民生服务热线12345升级优化', NULL, 756);
INSERT INTO `news` VALUES (5, NULL, '经济发展', NULL, '安定区作为\"中国马铃薯之乡\"，正式发布《马铃薯产业数字化发展规划(2024-2026年)》。\n\n规划目标：到2026年，建成智慧农业示范基地10个，马铃薯产业数字化覆盖率达到80%，产业链综合产值突破50亿元。\n\n重点建设：智慧种植系统、数字化加工体系、智慧物流配送、电商销售平台、科技研发创新。\n\n规划实施后，马铃薯种植亩均增收500元，带动农民就业3000人。', NULL, NULL, b'0', NULL, '2024-01-11 11:20:00.000000', '安定区农业农村局', 'PUBLISHED', '安定区发布马铃薯产业数字化发展规划，计划三年内建成智慧农业示范基地10个，推动传统农业转型升级...', '安定区马铃薯产业数字化发展规划发布', NULL, 892);
INSERT INTO `news` VALUES (6, NULL, '民生服务', NULL, '安定区中华路社区养老服务中心经过8个月的建设，今日正式投入使用。该中心总投资600万元，建筑面积1500平方米。\n\n服务功能：日间照料、康复理疗、健康管理、文娱活动、智慧养老、助餐配送。\n\n中心服务覆盖中华路周边5个社区，惠及老年人3000余名，建立\"15分钟养老服务圈\"。', NULL, NULL, b'0', NULL, '2024-01-10 14:30:00.000000', '安定区民政局', 'PUBLISHED', '中华路社区养老服务中心正式投入使用，为周边3000余名老年人提供日间照料、康复理疗、文娱活动等服务...', '中华路社区养老服务中心投入使用', NULL, 623);
INSERT INTO `news` VALUES (7, NULL, '民生服务', NULL, '安定区医保电子凭证推广应用取得显著成效，目前使用率已达90%，位居全市前列。\n\n主要功能：身份认证、就医购药结算、医保信息查询、业务在线办理。\n\n自去年3月启动推广以来，安定区参保人员10.2万人中，已有9.18万人激活使用电子凭证。使用电子凭证后，参保人员就医购药更加便捷，平均节省排队时间5分钟。', NULL, NULL, b'0', NULL, '2024-01-09 11:15:00.000000', '安定区医保局', 'PUBLISHED', '安定区医保电子凭证使用率达90%，参保群众可通过手机APP快速完成医保结算，看病就医更便民...', '安定区医保电子凭证使用率达90%', NULL, 834);
INSERT INTO `news` VALUES (8, NULL, '本地新闻', NULL, '安定区西川公园绿化改造提升工程历时5个月全面完成，总投资450万元。\n\n改造内容：新增绿化面积2万平方米，栽植乔木1200株、灌木8000株；新建健身步道1.5公里，设置健身器材30套；更换LED节能路灯60盏。\n\n公园改造完成后，日均接待游客量达2000人次，成为市民休闲健身的首选场所。', NULL, NULL, b'0', NULL, '2024-01-08 16:45:00.000000', '安定区园林局', 'PUBLISHED', '西川公园绿化改造提升工程全面完成，新增绿化面积2万平方米，成为市民休闲健身的好去处...', '西川公园绿化改造提升工程完成', NULL, 567);
INSERT INTO `news` VALUES (9, NULL, '本地新闻', NULL, '安定区第三小学新校区经过2年的建设，各项工程全面完工，将于今年9月正式开学。该项目总投资1.2亿元，占地面积50亩。\n\n建设特色：现代化教学设施、完善的功能区域、智慧校园系统、绿色生态环境。\n\n新校区设计规模为36个教学班，可容纳学生1200名，有效缓解城区入学压力。', NULL, NULL, b'0', NULL, '2024-01-07 10:20:00.000000', '安定区教育局', 'PUBLISHED', '安定区第三小学新校区建设完工，将于今年9月正式开学，新增学位1200个，有效缓解城区入学压力...', '安定区第三小学新校区9月正式开学', NULL, 912);
INSERT INTO `news` VALUES (10, NULL, '政策公告', NULL, '安定区住房公积金管理中心对个人住房公积金贷款政策进行调整。\n\n调整内容：个人贷款最高额度从40万元调整至50万元；贷款最长期限从25年延长至30年；二套住房首付比例从40%降至30%；五年期以上贷款利率为3.1%。\n\n政策调整后，预计每年可为职工节省购房成本约2000万元。', NULL, NULL, b'0', NULL, '2024-01-06 09:30:00.000000', '安定区住建局', 'PUBLISHED', '为支持职工改善住房条件，安定区住房公积金个人贷款最高额度调整至50万元，贷款期限延长至30年...', '安定区住房公积金个人贷款额度调整', NULL, 1156);
INSERT INTO `news` VALUES (11, NULL, '政策公告', NULL, '安定区政府决定设立小微企业创业基金，首期规模5000万元，专项用于支持小微企业创业发展。\n\n支持方式：低息贷款（年利率不超过3%，最高200万元）、融资担保（费率不超过0.8%）、股权投资、创业补贴（每户1-3万元）。\n\n力争三年内扶持小微企业500家，带动就业3000人。', NULL, NULL, b'0', NULL, '2024-01-05 15:10:00.000000', '安定区金融办', 'PUBLISHED', '安定区设立总额5000万元的小微企业创业基金，为创业者提供低息贷款和担保服务，激发创业活力...', '安定区设立小微企业创业基金', NULL, 789);
INSERT INTO `news` VALUES (12, NULL, '数字化建设', NULL, '安定区5G网络建设项目全面完成，共建设5G基站180个，实现城区和乡镇重点区域5G网络全覆盖。\n\n建设成果：城区5G网络覆盖率达100%，乡镇政府驻地覆盖率达95%；下载速率峰值可达1Gbps，网络时延低于10毫秒。\n\n5G网络建设预计将带动相关产业投资10亿元，创造就业岗位500个。', NULL, NULL, b'0', NULL, '2024-01-04 13:25:00.000000', '安定区工信局', 'PUBLISHED', '安定区5G基站建设项目完成，城区和乡镇重点区域实现5G网络全覆盖，为数字化发展奠定坚实基础...', '安定区5G基站建设覆盖城乡重点区域', NULL, 1034);
INSERT INTO `news` VALUES (13, NULL, '数字化建设', NULL, '安定区智慧城管系统经过6个月的建设调试，正式上线运行。该系统总投资800万元。\n\n主要功能：AI智能监控（部署摄像头120个）、无人机巡查（配备8架）、数字化派单、移动执法终端、公众参与平台。\n\n系统运行以来，市容环境违法行为下降40%，市民满意度提升至92%。', NULL, NULL, b'0', NULL, '2024-01-03 11:40:00.000000', '安定区城管局', 'PUBLISHED', '安定区智慧城管系统正式上线，通过AI监控、无人机巡查等技术手段，提升城市管理效率和精准度...', '安定区智慧城管系统正式上线运行', NULL, 876);
INSERT INTO `news` VALUES (14, NULL, '经济发展', NULL, '安定区马铃薯产业园二期项目举行开工仪式，项目总投资8亿元，占地面积1000亩。\n\n建设内容：深加工生产线10条（年加工能力50万吨）、冷链物流中心（库容10万吨）、研发检测中心、智能化包装线。\n\n项目建成后，年产值将达到15亿元，提供就业岗位2000个，直接带动农民增收5000万元。', NULL, NULL, b'0', NULL, '2024-01-02 14:55:00.000000', '安定区发改局', 'PUBLISHED', '安定区马铃薯产业园二期项目正式开工，总投资8亿元，建成后将成为西北地区最大的马铃薯深加工基地...', '安定区马铃薯产业园二期项目开工建设', NULL, 723);
INSERT INTO `news` VALUES (15, NULL, '经济发展', NULL, '2023年安定区电商产业发展取得显著成效，全年电商交易额突破15亿元，同比增长25%。\n\n发展成果：全区电商企业达到180家，个体网店2300家，电商从业人员超过5000人；\"安定马铃薯\"品牌价值突破10亿元。\n\n力争到2025年，电商交易额突破30亿元，打造西北地区重要的农产品电商基地。', NULL, NULL, b'0', NULL, '2024-01-01 16:30:00.000000', '安定区商务局', 'PUBLISHED', '2023年安定区电商交易额突破15亿元，同比增长25%，马铃薯、中药材等特色产品线上销售表现突出...', '安定区电商产业发展势头强劲', NULL, 945);
INSERT INTO `news` VALUES (16, NULL, '本地新闻', NULL, '解放路综合改造工程历时8个月全面完工并通车，该工程总投资2500万元。\n\n改造内容：道路从18米拓宽至26米；更新地下管网6公里；新增绿化带2000平方米；新建交通信号灯3处，划设停车位180个。\n\n改造后道路通行能力提升40%，高峰期拥堵时间缩短20分钟。', NULL, NULL, b'0', NULL, '2023-12-28 09:15:00.000000', '安定区住建局', 'PUBLISHED', '解放路综合改造工程历时8个月全面完工，道路拓宽、管网更新、绿化美化同步完成，沿线商户和居民出行更便利...', '解放路综合改造工程全面完工', NULL, 678);
INSERT INTO `news` VALUES (17, NULL, '民生服务', NULL, '安定区中医院新院区经过2年建设正式开诊，新院区总投资1.5亿元，占地面积30亩，建筑面积2万平方米。\n\n建设规模：设置床位300张，设置15个临床科室；配备CT、磁共振等先进医疗设备50余台套，总价值5000万元。\n\n实行中医药服务优惠政策，中医诊疗费减免20%，中药饮片价格下调10%。', NULL, NULL, b'0', NULL, '2023-12-25 14:20:00.000000', '安定区卫健局', 'PUBLISHED', '安定区中医院新院区正式开诊，设置床位300张，配备先进医疗设备，为群众提供更优质的中医药服务...', '安定区中医院新院区正式开诊', NULL, 892);
INSERT INTO `news` VALUES (18, NULL, '本地新闻', NULL, '安定区农村人居环境整治三年行动圆满收官，90%的行政村达到美丽乡村标准。\n\n整治成果：完成村庄清洁行动240个，清理垃圾3.2万吨；硬化村内道路320公里，安装路灯1200盏；改造农村户用卫生厕所1.8万户，卫生厕所普及率达到95%。\n\n农村人居环境改善带动乡村旅游发展，年接待游客30万人次，旅游收入1200万元。', NULL, NULL, b'0', NULL, '2023-12-22 11:30:00.000000', '安定区农业农村局', 'PUBLISHED', '安定区农村人居环境整治三年行动圆满收官，90%的行政村建成美丽乡村，农村面貌焕然一新...', '安定区农村人居环境整治成效显著', NULL, 534);
INSERT INTO `news` VALUES (19, NULL, '民生服务', NULL, '安定区职业技能培训基地正式揭牌成立，基地总投资800万元，年培训能力达5000人次。\n\n基地规模：建设培训教室12间，实训车间8个；开设电工、焊工、家政服务、电商运营等20个专业；聘请专业技能教师30名。\n\n年培训各类技能人才5000人次，培训后就业率达到90%以上。', NULL, NULL, b'0', NULL, '2023-12-20 16:45:00.000000', '安定区人社局', 'PUBLISHED', '安定区职业技能培训基地正式揭牌成立，年培训能力达5000人次，为劳动者就业创业提供技能支撑...', '安定区职业技能培训基地揭牌成立', NULL, 412);
INSERT INTO `news` VALUES (20, NULL, '本地新闻', NULL, '安定区成功获评甘肃省生态文明建设示范区，标志着全区生态环境保护和绿色发展水平迈上新台阶。\n\n创建成效：空气质量优良天数比例达95%以上；完成造林绿化15万亩，森林覆盖率达到12.5%；关停淘汰落后产能企业8家；绿色GDP占比达到65%。\n\n力争到2025年，建成国家级生态文明建设示范区。', NULL, NULL, b'0', NULL, '2023-12-18 10:10:00.000000', '安定区生态环境局', 'PUBLISHED', '安定区成功获评甘肃省生态文明建设示范区，生态环境质量持续改善，绿色发展水平不断提升...', '安定区获评省级生态文明建设示范区', NULL, 756);

-- ----------------------------
-- Table structure for news_images
-- ----------------------------
DROP TABLE IF EXISTS `news_images`;
CREATE TABLE `news_images`  (
  `news_id` bigint(20) NOT NULL,
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  INDEX `FKhcwu8kdkcw4mkqlygdq0g3dtq`(`news_id` ASC) USING BTREE,
  CONSTRAINT `FKhcwu8kdkcw4mkqlygdq0g3dtq` FOREIGN KEY (`news_id`) REFERENCES `news` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of news_images
-- ----------------------------

-- ----------------------------
-- Table structure for news_tags
-- ----------------------------
DROP TABLE IF EXISTS `news_tags`;
CREATE TABLE `news_tags`  (
  `news_id` bigint(20) NOT NULL,
  `tag` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  INDEX `FKi06sdgpsvq2oxtharq5q1rc3x`(`news_id` ASC) USING BTREE,
  CONSTRAINT `FKi06sdgpsvq2oxtharq5q1rc3x` FOREIGN KEY (`news_id`) REFERENCES `news` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of news_tags
-- ----------------------------

-- ----------------------------
-- Table structure for recruitment_jobs
-- ----------------------------
DROP TABLE IF EXISTS `recruitment_jobs`;
CREATE TABLE `recruitment_jobs`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '职位ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '职位标题',
  `company` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '公司名称',
  `company_logo` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '公司logo',
  `salary_range` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '薪资范围',
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '工作地点',
  `experience` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经验要求',
  `education` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学历要求',
  `job_type` enum('FULL_TIME','PART_TIME','INTERNSHIP','CONTRACT') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'FULL_TIME' COMMENT '工作类型',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '职位分类',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '职位描述',
  `contact_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'HR姓名',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系邮箱',
  `urgent` tinyint(1) NULL DEFAULT 0 COMMENT '是否紧急',
  `verified` tinyint(1) NULL DEFAULT 0 COMMENT '是否已认证',
  `view_count` int(11) NULL DEFAULT 0 COMMENT '浏览次数',
  `apply_count` int(11) NULL DEFAULT 0 COMMENT '申请次数',
  `status` enum('ACTIVE','PAUSED','CLOSED','EXPIRED') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'ACTIVE' COMMENT '状态',
  `publish_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `expire_time` datetime NULL DEFAULT NULL COMMENT '过期时间',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category`(`category`) USING BTREE,
  INDEX `idx_job_type`(`job_type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_location`(`location`) USING BTREE,
  INDEX `idx_publish_time`(`publish_time`) USING BTREE,
  INDEX `idx_urgent`(`urgent`) USING BTREE,
  INDEX `idx_verified`(`verified`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '招聘职位表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of recruitment_jobs
-- ----------------------------
INSERT INTO `recruitment_jobs` VALUES (1, '前端开发工程师', '智慧科技有限公司', NULL, '8000-15000', '兰州市城关区', '1-3年', '本科', 'FULL_TIME', 'IT互联网', '负责前端页面开发，熟悉Vue.js、React等框架', '张经理', '138****8888', NULL, 0, 1, 159, 23, 'ACTIVE', '2025-08-28 15:18:31', NULL, '2025-08-28 15:18:31', '2025-09-10 17:37:24');
INSERT INTO `recruitment_jobs` VALUES (2, '销售代表', '阳光贸易公司', NULL, '5000-10000', '兰州市七里河区', '不限', '大专', 'FULL_TIME', '销售', '负责产品销售，维护客户关系', '李经理', '139****7777', NULL, 1, 1, 89, 15, 'ACTIVE', '2025-08-28 15:18:31', NULL, '2025-08-28 15:18:31', '2025-08-28 15:18:31');
INSERT INTO `recruitment_jobs` VALUES (3, '兼职服务员', '美食餐厅', NULL, '20-25/小时', '兰州市安宁区', '不限', '不限', 'PART_TIME', '餐饮服务', '负责餐厅服务工作，工作时间灵活', '王经理', '137****6666', NULL, 0, 0, 68, 9, 'ACTIVE', '2025-08-28 15:18:31', NULL, '2025-08-28 15:18:31', '2026-05-11 10:29:55');
INSERT INTO `recruitment_jobs` VALUES (4, 'Java开发工程师', '创新软件公司', NULL, '10000-18000', '兰州市城关区', '3-5年', '本科', 'FULL_TIME', 'IT互联网', '负责后端系统开发，熟悉Spring Boot、MySQL等技术', '刘经理', '135****5555', NULL, 1, 1, 234, 45, 'ACTIVE', '2025-08-28 15:18:31', NULL, '2025-08-28 15:18:31', '2025-08-28 15:18:31');
INSERT INTO `recruitment_jobs` VALUES (5, '市场专员', '广告传媒公司', NULL, '4000-8000', '兰州市七里河区', '1-2年', '大专', 'FULL_TIME', '市场营销', '负责市场推广活动策划和执行', '陈经理', '136****4444', NULL, 0, 1, 123, 18, 'ACTIVE', '2025-08-28 15:18:31', NULL, '2025-08-28 15:18:31', '2025-08-28 15:18:31');
INSERT INTO `recruitment_jobs` VALUES (6, '数据标注员', '文化有限公司', NULL, '面议', '甘肃省定西市安定区市中心', NULL, NULL, 'FULL_TIME', '其他', '工作时间：工作日\n工作时长：8小时/天\n\n高端大气上档次', '招聘负责人', '13369329647', NULL, 0, 0, 0, 0, 'ACTIVE', '2025-09-10 15:41:57', NULL, '2025-09-10 15:41:57', '2025-09-10 15:41:57');
INSERT INTO `recruitment_jobs` VALUES (7, '收纳师', '321加油', NULL, '面议', '定西市市中心', NULL, NULL, 'FULL_TIME', '其他', '工作时间：工作日\n工作时长：不限\n\n能力强会收纳', '招聘负责人', '19658657895', NULL, 0, 0, 0, 0, 'ACTIVE', '2025-09-10 15:51:45', NULL, '2025-09-10 15:51:45', '2025-09-10 15:51:45');
INSERT INTO `recruitment_jobs` VALUES (8, '收纳师', '321加油', NULL, '面议', '定西市市中心', NULL, NULL, 'FULL_TIME', '其他', '工作时间：工作日\n工作时长：不限\n\n能力强会收纳', '招聘负责人', '19658657895', NULL, 0, 0, 0, 0, 'ACTIVE', '2025-09-10 15:52:01', NULL, '2025-09-10 15:52:01', '2025-09-10 15:52:01');
INSERT INTO `recruitment_jobs` VALUES (9, 't a', 'sryt', NULL, '10K-15K', '的官方固件', NULL, NULL, 'FULL_TIME', '其他', '工作时间：和\n工作时长：热一热挺好\n\n和他的', '招聘负责人', '13369658547', NULL, 0, 0, 0, 0, 'ACTIVE', '2025-09-10 16:12:14', NULL, '2025-09-10 16:12:14', '2025-09-10 16:12:14');
INSERT INTO `recruitment_jobs` VALUES (10, '这厮', '有心goon公司', NULL, '5K-10K', '市中心', NULL, NULL, 'PART_TIME', '其他', '工作时间：工作日\n工作时长：8小时/天\n\n高端大气上档次', '招聘负责人', '14458963256', NULL, 0, 0, 0, 0, 'ACTIVE', '2025-09-10 16:16:12', NULL, '2025-09-10 16:16:12', '2025-09-10 16:16:12');
INSERT INTO `recruitment_jobs` VALUES (11, '大王', '有限公司', NULL, '面议', '定西市', NULL, NULL, 'INTERNSHIP', '其他', '工作时间：工作日\n工作时长：8小时/天\n\n高大上', '招聘负责人', '16654521236', NULL, 0, 0, 0, 0, 'ACTIVE', '2025-09-10 16:28:59', NULL, '2025-09-10 16:28:59', '2025-09-10 16:28:59');
INSERT INTO `recruitment_jobs` VALUES (12, '大王', '有限公司', NULL, '面议', '定西市', NULL, NULL, 'INTERNSHIP', '其他', '工作时间：工作日\n工作时长：8小时/天\n\n高大上', '招聘负责人', '16654521236', NULL, 0, 0, 0, 0, 'ACTIVE', '2025-09-10 16:29:08', NULL, '2025-09-10 16:29:08', '2025-09-10 16:29:08');
INSERT INTO `recruitment_jobs` VALUES (13, '湖公园', '是的后果是本人', NULL, '3K-5K', '大学', NULL, NULL, 'FULL_TIME', '其他', '工作时间：周末\n工作时长：8小时/天\n\n荒废的时光北方人虽然', '招聘负责人', '13365254147', NULL, 0, 0, 2, 0, 'ACTIVE', '2025-09-10 16:34:43', NULL, '2025-09-10 16:34:43', '2025-09-11 08:55:20');
INSERT INTO `recruitment_jobs` VALUES (14, '数据标注员', '知识文化有限公司', NULL, '5K-10K', '甘肃省兰州市城关区雁滩路', NULL, NULL, 'FULL_TIME', '其他', '工作时间：工作日\n工作时长：8小时/天\n\n熟练掌握python、Java、c++等一门编程语言\n学习能力强、适应能力强、接受岗位变动\n弹性工作制', '招聘负责人', '19219313941', NULL, 0, 0, 3, 0, 'ACTIVE', '2025-09-11 09:14:31', NULL, '2025-09-11 09:14:31', '2025-09-11 09:24:08');
INSERT INTO `recruitment_jobs` VALUES (15, 'v咖啡因吉非替尼', '高级法院提', NULL, '面议', '场交易条件', NULL, NULL, 'FULL_TIME', '其他', '工作时间：关键词\n工作时长：过几天\n\n基于亏了的今天付款', '招聘负责人', '15623548654', NULL, 0, 0, 8, 0, 'ACTIVE', '2025-09-11 09:18:19', NULL, '2025-09-11 09:18:19', '2025-09-11 17:48:45');
INSERT INTO `recruitment_jobs` VALUES (16, '都分给色如果', '的故事让他回家', NULL, '面议', '健康干预', NULL, NULL, 'FULL_TIME', '其他', '工作时间：防火等级\n工作时长：打个电话\n\n保护建筑工务俄官方的看法iu给', '招聘负责人', '15624589658', NULL, 0, 0, 13, 0, 'ACTIVE', '2025-09-11 09:23:09', NULL, '2025-09-11 09:23:09', '2025-09-11 09:38:48');
INSERT INTO `recruitment_jobs` VALUES (17, 'ai训练师', '前途光明企业文化', NULL, '3K-5K', '甘肃省兰州市城关区雁滩西路', '1-3年', '本科', 'FULL_TIME', '其他', '工作时间：工作日\n工作时长：8小时/天\n\n熟练掌握一门编程语言\n热情开朗', '招聘负责人', '19219313941', NULL, 0, 0, 8, 0, 'ACTIVE', '2025-09-11 09:42:23', NULL, '2025-09-11 09:42:24', '2025-09-11 14:46:22');
INSERT INTO `recruitment_jobs` VALUES (18, '新媒体运营', '321上链接', NULL, '3K-5K', '甘肃省兰州市城关区九洲大道', '1-3年', '本科', 'PART_TIME', '其他', '工作时间：工作日\n工作时长：8小时/天\n\n热情开朗、团结集体\n学习能力强、能够接受岗位的变动', '招聘负责人', '13369632568', NULL, 0, 0, 21, 9, 'ACTIVE', '2025-09-11 14:20:21', NULL, '2025-09-11 14:20:21', '2026-05-11 10:56:22');
INSERT INTO `recruitment_jobs` VALUES (19, '数据标注员', '阳光灿烂文化公司', NULL, '面议', '甘肃省兰州市', '不限', '不限', 'FULL_TIME', '其他', '抗压能力强，接受岗位变动', '小圆', '13369326954', '1365458965@qq.com', 0, 0, 0, 0, 'ACTIVE', '2025-09-28 17:07:20', NULL, '2025-09-28 17:07:20', '2025-09-28 17:07:20');
INSERT INTO `recruitment_jobs` VALUES (20, 'ai训练师', '阳光灿烂文化有限公司', NULL, '5K-8K', '甘肃省定西市安定区福台街', '应届毕业生', '不限', 'FULL_TIME', '其他', '对文本、图片、语音、视频等进行标注，积极乐观、抗压能力强，能够接受加班和调休', '张筱原', '13369329647', '', 0, 0, 0, 0, 'ACTIVE', '2025-10-17 13:37:45', NULL, '2025-10-17 13:37:45', '2025-10-17 13:37:45');
INSERT INTO `recruitment_jobs` VALUES (21, '画家', '中国画家公司', NULL, '9k', '安定区', '应届毕业生', '硕士', 'FULL_TIME', '其他', '画画', '上官婉儿', '19856323333', '', 0, 0, 1, 1, 'ACTIVE', '2026-05-11 10:25:17', NULL, '2026-05-11 10:25:17', '2026-10-28 09:17:59');

-- ----------------------------
-- Table structure for resume_files
-- ----------------------------
DROP TABLE IF EXISTS `resume_files`;
CREATE TABLE `resume_files`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `application_id` bigint(20) NULL DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `deleted_at` datetime(6) NULL DEFAULT NULL,
  `download_count` int(11) NULL DEFAULT NULL,
  `file_hash` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `file_size` bigint(20) NOT NULL,
  `file_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `is_deleted` bit(1) NULL DEFAULT NULL,
  `last_downloaded_at` datetime(6) NULL DEFAULT NULL,
  `mime_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `original_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `stored_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `upload_status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of resume_files
-- ----------------------------

-- ----------------------------
-- Table structure for specialties
-- ----------------------------
DROP TABLE IF EXISTS `specialties`;
CREATE TABLE `specialties`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `certification` json NULL,
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `features` json NULL,
  `image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `images` json NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `nutritional_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `origin` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `price` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `production_process` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `purchase_channels` json NULL,
  `sales_count` bigint(20) NULL DEFAULT NULL,
  `season` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `short_desc` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `sort_order` int(11) NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `storage_method` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `town_id` bigint(20) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `view_count` bigint(20) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of specialties
-- ----------------------------
INSERT INTO `specialties` VALUES (1, '工艺品', '[\"非遗工艺\", \"手工认证\"]', '0512-23456002', '2025-09-16 11:54:22.000000', '采用当地优质竹材，运用传统编织工艺制作。产品包括竹篮、竹席、装饰品等，工艺精美，实用性强。', '[\"纯手工制作\", \"环保材料\", \"传统工艺\"]', '/images/towns/square.jpg', '[\"/images/specialties/bamboo1.jpg\", \"/images/specialties/bamboo2.jpg\"]', '手工竹编', '环保天然，有益身心健康', '古韵镇', '50-200元', '选用3年生优质竹材，经过选材、劈篾、编织、整形等工序', '[\"古韵镇手工艺作坊\", \"文化街商铺\", \"网络平台\"]', 12, '四季供应', '古韵镇传统工艺品', 90, 'ACTIVE', '干燥通风处保存，防潮防虫', 2, '2025-09-16 11:55:08.000000', 34);
INSERT INTO `specialties` VALUES (2, '茶叶', '[\"有机认证\", \"绿色食品\"]', '0512-34567003', '2025-10-16 14:06:18.000000', '生长在海拔800米以上的高山茶园，云雾缭绕，茶叶品质优良。采用有机种植，无农药残留，口感清香回甘。', '[\"有机种植\", \"高山云雾\", \"清香回甘\"]', '/images/towns/crop.jpg', '[\"/images/specialties/tea1.jpg\", \"/images/specialties/tea2.jpg\"]', '有机茶叶', '富含茶多酚、氨基酸等营养成分，具有抗氧化、降脂等功效', '绿水镇', '120-300元/斤', '采用传统工艺，经过采摘、萎凋、杀青、揉捻、干燥等工序', '[\"绿水镇茶园直销\", \"茶叶专卖店\", \"电商平台\"]', 15, '春茶最佳', '绿水镇高山茶', 96, 'ACTIVE', '密封干燥保存，避免异味', 3, '2025-10-16 14:05:52.000000', 32);

-- ----------------------------
-- Table structure for town_culture_banners
-- ----------------------------
DROP TABLE IF EXISTS `town_culture_banners`;
CREATE TABLE `town_culture_banners`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `background_color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `click_count` bigint(20) NULL DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `created_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `end_time` datetime(6) NULL DEFAULT NULL,
  `external_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `link_type` enum('TOWN','ATTRACTION','SPECIALTY','EXTERNAL','NONE') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'NONE',
  `position` enum('LEFT','CENTER','RIGHT') CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'CENTER',
  `sort_order` int(11) NULL DEFAULT NULL,
  `start_time` datetime(6) NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `subtitle` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `target_id` bigint(20) NULL DEFAULT NULL,
  `text_color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of town_culture_banners
-- ----------------------------
INSERT INTO `town_culture_banners` VALUES (1, '#4682B4', 13, '2025-09-16 13:34:33.000000', 'Mike', '展示乡村振兴建设成果，美丽乡村新面貌。', '2024-12-31 23:59:59.000000', NULL, '/images/towns/gym.jpg', 'EXTERNAL', 'CENTER', 60, '2024-01-01 00:00:00.000000', 'ACTIVE', '美丽乡村，幸福生活', 3, '#FFFFFF', '乡村振兴成果展', '2025-09-16 13:34:21.000000');
INSERT INTO `town_culture_banners` VALUES (2, '#228B22', 23, '2025-09-16 13:40:50.000000', 'Mike', '绿水镇有机茶叶生长在海拔800米以上的高山茶园，云雾缭绕，茶叶品质优良。', '0024-12-31 23:59:59.000000', NULL, '/images/towns/countryside.jpg', 'EXTERNAL', 'RIGHT', 80, '2024-01-01 00:00:00.000000', 'ACTIVE', '高山云雾，香茗飘香', 2, '#FFFFFF', '绿水有机茶', '2025-09-16 13:40:02.000000');
INSERT INTO `town_culture_banners` VALUES (3, '#228B22', 13, '2025-10-15 17:01:35.000000', 'Mike', '种植基地', '2025-10-15 17:02:01.000000', NULL, '/images/towns/crop.jpg', 'EXTERNAL', 'CENTER', 80, '2025-10-15 17:03:09.000000', 'ACTIVE', '马铃薯种植', 1, '#FFFFFF', '有机植物', '2025-10-15 17:03:53.000000');
INSERT INTO `town_culture_banners` VALUES (4, '#228B22', 23, '2025-10-15 17:09:05.000000', 'Mike', '绿水青山', '2025-10-15 17:09:34.000000', NULL, '/images/towns/temple.jpg', 'EXTERNAL', 'CENTER', 60, '2025-10-15 17:10:32.000000', 'ACTIVE', '著名景点', 4, '#FFFFFF', '建筑', '2025-10-15 17:11:09.000000');
INSERT INTO `town_culture_banners` VALUES (5, '#4682B4', 13, '2025-10-15 17:11:39.000000', 'Mike', '夜景', '2025-10-15 17:12:04.000000', NULL, '/images/towns/night.jpg', 'EXTERNAL', 'CENTER', 60, '2025-10-15 17:13:06.000000', 'ACTIVE', '夜晚风景', 5, '#FFFFFF', '景色', '2025-10-15 17:13:38.000000');
INSERT INTO `town_culture_banners` VALUES (6, '#4682B4', 23, '2025-10-15 17:14:00.000000', 'Mike', '广场', '2025-10-15 17:14:20.000000', NULL, '/images/towns/square.jpg', 'EXTERNAL', 'CENTER', 80, '2025-10-15 17:15:02.000000', 'ACTIVE', '大广场', 6, '#FFFFFF', '仰拍广场', '2025-10-15 17:15:53.000000');

-- ----------------------------
-- Table structure for towns
-- ----------------------------
DROP TABLE IF EXISTS `towns`;
CREATE TABLE `towns`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `area` decimal(10, 2) NULL DEFAULT NULL,
  `attractions` json NULL,
  `contact_address` varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `coordinates` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `features` json NULL,
  `image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `industry` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `location` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `population` decimal(8, 2) NULL DEFAULT NULL,
  `short_desc` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `sort_order` int(11) NULL DEFAULT NULL,
  `specialties` json NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `view_count` bigint(20) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of towns
-- ----------------------------
INSERT INTO `towns` VALUES (1, 85.60, '[\"桃花园\", \"桃花酒庄\", \"民俗文化村\"]', '桃花镇政府大楼', '0512-12345678', '118.12345,32.67890', '2025-09-16 11:34:31.000000', '以桃花文化闻名的美丽乡镇，春季桃花盛开，吸引众多游客前来观赏。镇内有桃花园、桃花酒庄、民俗文化村等特色景点。', '[\"桃花节\", \"民俗文化\", \"生态旅游\"]', '/images/towns/countryside.jpg', '旅游业', '位于市东北部', '桃花镇', 3.20, '桃花文化旅游小镇', 100, '[\"桃花酒\", \"桃花糕\", \"桃花蜜\"]', 'ACTIVE', '2025-09-16 11:34:17.000000', 1300);
INSERT INTO `towns` VALUES (2, 92.30, '[\"明清古街\", \"古戏台\", \"文庙\"]', '古韵镇文化中心', '0512-23456789', '117.98765,32.54321', '2025-10-16 13:39:41.000000', '保存完好的古建筑群，传承千年文化底蕴，是重要的历史文化遗产。古镇内有明清古街、传统手工艺作坊、古戏台等。', '[\"古建筑\", \"非遗传承\", \"文化旅游\"]', '/images/towns/gym.jpg', '文化产业', '位于市西南部', '古韵镇', 2.80, '历史文化名镇', 90, '[\"手工竹编\", \"传统糕点\", \"古法酿酒\"]', 'ACTIVE', '2025-10-16 13:39:59.000000', 1200);

-- ----------------------------
-- Table structure for user_feedback
-- ----------------------------
DROP TABLE IF EXISTS `user_feedback`;
CREATE TABLE `user_feedback`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `admin_id` bigint(20) NULL DEFAULT NULL,
  `admin_reply` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `contact_info` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `device_info` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `feedback_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `priority` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `processed_at` datetime(6) NULL DEFAULT NULL,
  `rating` int(11) NULL DEFAULT NULL,
  `resolved_at` datetime(6) NULL DEFAULT NULL,
  `source` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `tags` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `updated_at` datetime(6) NULL DEFAULT NULL,
  `user_id` bigint(20) NULL DEFAULT NULL,
  `version` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_feedback
-- ----------------------------
INSERT INTO `user_feedback` VALUES (1, 35, '尽快解决', '13524589654', '专业123', '2025-09-29 09:29:38.449120', 'devtools iOS 10.0 | iPhone 12/13 (Pro) | 微信8.0', 'SUGGESTION', 'MEDIUM', '2026-05-13 11:02:20.668000', NULL, NULL, 'miniprogram', 'PROCESSING', NULL, '2026-05-13 11:02:20.683000', 123, '8.0.5');
INSERT INTO `user_feedback` VALUES (2, 35, '1', NULL, '1321234324', '2026-05-13 11:02:50.789000', 'devtools iOS 10.0 | iPhone 12/13 (Pro) | 微信8.0', 'BUG', 'HIGH', '2026-05-13 11:03:02.600000', NULL, '2026-05-13 11:03:34.914000', 'miniprogram', 'RESOLVED', NULL, '2026-05-13 11:03:34.914000', 123, '8.0.5');

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `openid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '微信openid',
  `unionid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '微信unionid',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像URL',
  `gender` tinyint(4) NULL DEFAULT NULL COMMENT '性别：0-未知，1-男，2-女',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `id_card` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '身份证号',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市',
  `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '省份',
  `country` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '国家',
  `language` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'zh_CN' COMMENT '语言',
  `status` tinyint(4) NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
  `points` int(11) NULL DEFAULT 0 COMMENT '积分',
  `level` tinyint(4) NULL DEFAULT 1 COMMENT '用户等级',
  `last_login_at` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `login_count` int(11) NULL DEFAULT 0 COMMENT '登录次数',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `openid`(`openid`) USING BTREE,
  UNIQUE INDEX `UK_badofxhbq3oi2d4u7fj8w1kt8`(`openid`) USING BTREE,
  UNIQUE INDEX `unionid`(`unionid`) USING BTREE,
  UNIQUE INDEX `UK_lgkwjwm7eofyvoxvcrj8la4n5`(`unionid`) USING BTREE,
  INDEX `idx_openid`(`openid`) USING BTREE,
  INDEX `idx_phone`(`phone`) USING BTREE,
  INDEX `idx_id_card`(`id_card`) USING BTREE
) ENGINE = MyISAM AUTO_INCREMENT = 38 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (1, 'test_openid_001', NULL, '张三', NULL, NULL, '13800138001', NULL, '张三', NULL, NULL, '兰州市', '甘肃省', '中国', 'zh_CN', 1, 100, 1, NULL, 5, '2025-08-28 15:18:31', '2025-08-28 15:18:31');
INSERT INTO `users` VALUES (2, 'test_openid_002', NULL, '李四', NULL, NULL, '13800138002', NULL, '李四', NULL, NULL, '兰州市', '甘肃省', '中国', 'zh_CN', 1, 200, 2, NULL, 10, '2025-08-28 15:18:31', '2025-08-28 15:18:31');
INSERT INTO `users` VALUES (3, 'test_openid_003', NULL, '王五', NULL, NULL, '13800138003', NULL, '王五', NULL, NULL, '兰州市', '甘肃省', '中国', 'zh_CN', 1, 50, 1, NULL, 3, '2025-08-28 15:18:31', '2025-08-28 15:18:31');
INSERT INTO `users` VALUES (4, 'phone_13900139001', NULL, '139****9001', '/images/default-avatar.png', 0, '13900139001', NULL, NULL, NULL, NULL, '兰州市', '甘肃省', '中国', 'zh_CN', 1, 0, 1, '2025-08-29 13:30:57', 2, '2025-08-29 11:59:33', '2025-08-29 13:30:57');
INSERT INTO `users` VALUES (5, 'phone_13369329647', NULL, '小圆', '/images/default-avatar.png', 0, '13369329647', NULL, '张筱原', NULL, NULL, '兰州市', '甘肃省', '中国', 'zh_CN', 1, 0, 1, '2025-11-03 10:51:20', 36, '2025-08-29 13:40:18', '2025-11-03 10:51:20');
INSERT INTO `users` VALUES (6, 'oJrVL1_s35Rni07dzfVwIPTkCx2M', NULL, '微信用户', 'https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132', 0, NULL, NULL, NULL, NULL, NULL, '', '', '', '', 1, 0, 1, '2025-09-09 09:03:06', 2, '2025-09-01 14:19:39', '2025-09-09 09:03:06');
INSERT INTO `users` VALUES (7, 'phone_19219313941', NULL, '192****3941', '/images/default-avatar.png', NULL, '19219313941', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-01 15:52:53', 2, '2025-09-01 15:37:25', '2025-09-01 15:52:53');
INSERT INTO `users` VALUES (8, 'phone_17393283163', NULL, '173****3163', '/images/default-avatar.png', NULL, '17393283163', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-01 15:41:38', 2, '2025-09-01 15:41:38', '2025-09-01 15:41:38');
INSERT INTO `users` VALUES (9, 'phone_18593228497', NULL, '185****8497', '/images/default-avatar.png', NULL, '18593228497', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-01 15:43:13', 2, '2025-09-01 15:43:13', '2025-09-01 15:43:13');
INSERT INTO `users` VALUES (10, 'phone_17393283150', NULL, '173****3150', '/images/default-avatar.png', NULL, '17393283150', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-08 15:51:09', 3, '2025-09-02 08:45:47', '2025-09-08 15:51:09');
INSERT INTO `users` VALUES (11, 'phone_18526586254', NULL, '185****6254', '/images/default-avatar.png', NULL, '18526586254', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-09 08:56:44', 2, '2025-09-09 08:56:44', '2025-09-09 08:56:44');
INSERT INTO `users` VALUES (12, 'phone_13369396472', NULL, '133****6472', '/images/default-avatar.png', NULL, '13369396472', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-09 09:01:41', 2, '2025-09-09 09:01:41', '2025-09-09 09:01:41');
INSERT INTO `users` VALUES (13, 'phone_15245658562', NULL, '152****8562', '/images/default-avatar.png', NULL, '15245658562', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-09 09:02:41', 2, '2025-09-09 09:02:41', '2025-09-09 09:02:41');
INSERT INTO `users` VALUES (14, 'phone_15623654526', NULL, '156****4526', '/images/default-avatar.png', NULL, '15623654526', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-09 09:15:37', 2, '2025-09-09 09:15:37', '2025-09-09 09:15:37');
INSERT INTO `users` VALUES (15, 'phone_14525632568', NULL, '145****2568', '/images/default-avatar.png', NULL, '14525632568', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-10 08:54:58', 2, '2025-09-10 08:54:58', '2025-09-10 08:54:58');
INSERT INTO `users` VALUES (16, 'phone_13365896547', NULL, '133****6547', '/images/default-avatar.png', NULL, '13365896547', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-10 15:18:50', 2, '2025-09-10 15:18:50', '2025-09-10 15:18:50');
INSERT INTO `users` VALUES (17, 'phone_13365658965', NULL, '133****8965', '/images/default-avatar.png', NULL, '13365658965', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-10 15:31:44', 2, '2025-09-10 15:31:44', '2025-09-10 15:31:44');
INSERT INTO `users` VALUES (18, 'phone_15563256987', NULL, '155****6987', '/images/default-avatar.png', NULL, '15563256987', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-10 15:39:32', 2, '2025-09-10 15:39:32', '2025-09-10 15:39:33');
INSERT INTO `users` VALUES (19, 'phone_14562365895', NULL, '145****5895', '/images/default-avatar.png', NULL, '14562365895', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-10 15:43:09', 2, '2025-09-10 15:43:09', '2025-09-10 15:43:09');
INSERT INTO `users` VALUES (20, 'phone_14525865958', NULL, '145****5958', '/images/default-avatar.png', NULL, '14525865958', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-10 15:50:07', 2, '2025-09-10 15:50:07', '2025-09-10 15:50:07');
INSERT INTO `users` VALUES (21, 'phone_13365698547', NULL, '133****8547', '/images/default-avatar.png', NULL, '13365698547', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-10 16:11:25', 2, '2025-09-10 16:11:25', '2025-09-10 16:11:25');
INSERT INTO `users` VALUES (22, 'phone_16696584745', NULL, '166****4745', '/images/default-avatar.png', NULL, '16696584745', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-10 16:12:45', 2, '2025-09-10 16:12:45', '2025-09-10 16:12:45');
INSERT INTO `users` VALUES (23, 'phone_13365658587', NULL, '133****8587', '/images/default-avatar.png', NULL, '13365658587', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-10 16:13:52', 2, '2025-09-10 16:13:52', '2025-09-10 16:13:52');
INSERT INTO `users` VALUES (24, 'phone_16654856932', NULL, '166****6932', '/images/default-avatar.png', NULL, '16654856932', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-10 16:27:00', 2, '2025-09-10 16:27:00', '2025-09-10 16:27:00');
INSERT INTO `users` VALUES (25, 'phone_15452632541', NULL, '154****2541', '/images/default-avatar.png', NULL, '15452632541', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-10 16:33:42', 2, '2025-09-10 16:33:42', '2025-09-10 16:33:42');
INSERT INTO `users` VALUES (26, 'phone_13369632471', NULL, '133****2471', '/images/default-avatar.png', NULL, '13369632471', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-10 16:53:11', 2, '2025-09-10 16:53:11', '2025-09-10 16:53:11');
INSERT INTO `users` VALUES (27, 'phone_13369632564', NULL, '133****2564', '/images/default-avatar.png', NULL, '13369632564', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-12 09:09:22', 2, '2025-09-12 09:09:22', '2025-09-12 09:09:22');
INSERT INTO `users` VALUES (28, 'phone_14563256589', NULL, '145****6589', '/images/default-avatar.png', NULL, '14563256589', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-12 09:40:30', 2, '2025-09-12 09:40:30', '2025-09-12 09:40:30');
INSERT INTO `users` VALUES (29, 'phone_13369396476', NULL, '133****6476', '/images/default-avatar.png', NULL, '13369396476', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-12 14:45:41', 2, '2025-09-12 14:45:41', '2025-09-12 14:45:41');
INSERT INTO `users` VALUES (30, 'phone_13369658745', NULL, '133****8745', '/images/default-avatar.png', NULL, '13369658745', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-12 16:13:01', 2, '2025-09-12 16:13:01', '2025-09-12 16:13:01');
INSERT INTO `users` VALUES (31, 'phone_15563254147', NULL, '155****4147', '/images/default-avatar.png', NULL, '15563254147', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-15 10:40:24', 2, '2025-09-15 10:40:24', '2025-09-15 10:40:24');
INSERT INTO `users` VALUES (32, 'phone_13369656547', NULL, '小圆', '/images/default-avatar.png', NULL, '13369656547', NULL, '张小圆', NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2025-09-17 11:17:13', 2, '2025-09-17 11:17:12', '2025-09-22 10:18:42');
INSERT INTO `users` VALUES (33, 'phone_19829200690', NULL, '198****0690', '/images/default-avatar.png', NULL, '19829200690', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2026-05-07 15:02:04', 2, '2026-05-07 15:02:04', '2026-05-07 15:02:04');
INSERT INTO `users` VALUES (34, 'phone_18509420423', NULL, '185****0423', '/images/default-avatar.png', NULL, '18509420423', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2026-05-12 15:20:30', 4, '2026-05-11 09:18:04', '2026-05-12 15:20:30');
INSERT INTO `users` VALUES (35, 'phone_13800138000', NULL, '138****8000', '/images/default-avatar.png', NULL, '13800138000', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2026-05-15 10:24:18', 3, '2026-05-11 16:11:25', '2026-05-15 10:24:18');
INSERT INTO `users` VALUES (36, 'phone_13369656544', NULL, '133****6544', '/images/default-avatar.png', NULL, '13369656544', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'zh_CN', 1, 0, 1, '2026-10-28 10:10:33', 2, '2026-10-28 10:10:33', '2026-10-28 10:10:33');
INSERT INTO `users` VALUES (37, 'oezMb7cRW-YNhsk0bJUrGlb0kJmU', NULL, 'Dejavu', 'https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132', NULL, '18509420423', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, 0, 1, '2026-10-28 11:55:23', 3, '2026-10-28 10:32:11', '2026-10-28 11:55:23');

-- ----------------------------
-- Table structure for venue_bookings
-- ----------------------------
DROP TABLE IF EXISTS `venue_bookings`;
CREATE TABLE `venue_bookings`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `booking_date` date NOT NULL,
  `booking_number` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '预约用户ID',
  `created_at` datetime(6) NOT NULL,
  `people_count` int(11) NULL DEFAULT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `purpose` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `time_slot` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `venue_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_m6v6d4v3lnmcxgo76f0qepe7e`(`booking_number` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of venue_bookings
-- ----------------------------
INSERT INTO `venue_bookings` VALUES (1, '2025-11-16', 'BK20251017143901366', 34, '2025-10-17 14:39:01.185779', 3, '13369329647', '陶冶情操', 'CANCELLED', '14:00-16:00', '2026-05-15 16:48:47.059000', '市博物馆');
INSERT INTO `venue_bookings` VALUES (2, '2025-11-14', 'BK20251017145626950', NULL, '2025-10-17 14:56:26.335246', 3, '13369329647', '陶冶情操', 'CONFIRMED', '16:00-18:00', '2026-05-15 16:48:27.580000', '市文化馆');
INSERT INTO `venue_bookings` VALUES (3, '2026-05-11', 'BK20260511141035062', NULL, '2026-05-11 14:10:35.092000', 1, '19968954512', '', 'CONFIRMED', '16:00-18:00', '2026-05-13 11:50:55.133000', '市图书馆');

SET FOREIGN_KEY_CHECKS = 1;

ALTER TABLE towns ADD COLUMN images JSON NULL;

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
