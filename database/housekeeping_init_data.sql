-- 家政服务初始化数据脚本
USE smartcity;

-- 插入家政公司数据
INSERT INTO housekeeping_companies (
    name, contact_person, phone, work_time, address, rating, order_count, description, 
    license_number, established_date, staff_count, latitude, longitude, status, verified, 
    hourly_rate, service_areas, business_hours, min_service_hours, advance_booking_days
) VALUES
('阳光家政', '张经理', '13812345678', '周一至周日 8:00-20:00', 
 '智慧城市小区东门200米', 4.8, 2568, '专业提供家庭保洁、月嫂、育儿嫂等多种家政服务，拥有10年服务经验，持证上岗，安全可靠。',
 '91110000000000001X', '2014-03-15', 85, 39.906217, 116.391244, 'ACTIVE', TRUE, 
 50.00, '["朝阳区", "海淀区", "东城区"]', '08:00-20:00', 2, 1),

('家和万事兴家政', '李经理', '13987654321', '周一至周六 8:30-19:30', 
 '智慧城市商业广场B座302室', 4.6, 1897, '提供全方位家政服务，专注于高品质家庭服务，所有员工均经过严格筛选和培训，服务有保障。',
 '91110000000000002X', '2016-07-20', 62, 39.908123, 116.393456, 'ACTIVE', TRUE, 
 45.00, '["西城区", "丰台区", "石景山区"]', '08:30-19:30', 2, 1),

('金牌管家', '王总监', '13500123456', '全年无休 7:00-21:00', 
 '智慧城市科技园3号楼1单元101', 4.9, 1256, '高端家政服务提供商，专业私人管家、高端保洁、宠物护理等服务，服务品质卓越。',
 '91110000000000003X', '2018-01-10', 45, 39.910456, 116.395678, 'ACTIVE', TRUE, 
 80.00, '["朝阳区", "海淀区", "顺义区"]', '07:00-21:00', 3, 2),

('温馨家园', '刘女士', '13611223344', '周一至周日 8:00-18:00', 
 '智慧城市新区民生大厦15楼', 4.5, 986, '专注于母婴护理、老人照护服务，拥有专业的护理团队和丰富的服务经验。',
 '91110000000000004X', '2019-05-08', 38, 39.912789, 116.397890, 'ACTIVE', TRUE, 
 60.00, '["大兴区", "通州区", "亦庄开发区"]', '08:00-18:00', 4, 1),

('便民家政', '陈师傅', '13799887766', '周一至周日 9:00-17:00', 
 '智慧城市老城区建设路88号', 4.2, 743, '提供基础家政服务，价格实惠，服务贴心，是普通家庭的理想选择。',
 '91110000000000005X', '2020-09-12', 25, 39.904567, 116.389012, 'ACTIVE', FALSE, 
 35.00, '["东城区", "西城区", "崇文区"]', '09:00-17:00', 2, 0);

-- 插入公司服务项目
INSERT INTO company_services (company_id, service) VALUES
(1, '保洁'), (1, '月嫂'), (1, '育儿嫂'), (1, '家电维修'),
(2, '保洁'), (2, '养老护理'), (2, '管道疏通'), (2, '搬家服务'),
(3, '高端保洁'), (3, '私人管家'), (3, '宠物护理'), (3, '园艺服务'),
(4, '月嫂'), (4, '育儿嫂'), (4, '养老护理'), (4, '保洁'),
(5, '保洁'), (5, '家电维修'), (5, '管道疏通');

-- 公司图片表已移除，不再需要logo相关数据

-- 插入服务人员数据
INSERT INTO housekeeping_staff (
    company_id, name, avatar, phone, gender, age, experience_years, specialties, certifications,
    rating, service_count, introduction, health_certificate, background_check, status, hourly_rate, available_hours
) VALUES
(1, '王阿姨', '/images/staff/wang1.jpg', '13801234567', 'FEMALE', 45, 8, 
 '["家庭保洁", "深度清洁", "厨房清洁"]', '["保洁员证书", "健康证"]', 
 4.9, 156, '经验丰富的保洁阿姨，工作认真负责，擅长各类家居清洁。', 'HC202401001', TRUE, 'ACTIVE', 50.00,
 '{"monday": ["08:00-18:00"], "tuesday": ["08:00-18:00"], "wednesday": ["08:00-18:00"]}'),

(1, '李月嫂', '/images/staff/li1.jpg', '13802345678', 'FEMALE', 38, 12, 
 '["产妇护理", "新生儿护理", "月子餐"]', '["月嫂证书", "营养师证", "健康证"]', 
 4.8, 89, '专业月嫂，有丰富的产妇和新生儿护理经验，月子餐制作精美。', 'HC202401002', TRUE, 'ACTIVE', 200.00,
 '{"monday": ["全天"], "tuesday": ["全天"], "wednesday": ["全天"]}'),

(2, '张师傅', '/images/staff/zhang1.jpg', '13803456789', 'MALE', 42, 15, 
 '["家电维修", "水电维修", "管道疏通"]', '["电工证", "水暖工证", "健康证"]', 
 4.7, 234, '技术过硬的维修师傅，各类家电和水电问题都能快速解决。', 'HC202401003', TRUE, 'ACTIVE', 80.00,
 '{"monday": ["09:00-17:00"], "tuesday": ["09:00-17:00"], "friday": ["09:00-17:00"]}'),

(3, '赵管家', '/images/staff/zhao1.jpg', '13804567890', 'FEMALE', 35, 10, 
 '["私人管家", "高端保洁", "家务管理"]', '["管家证书", "礼仪证书", "健康证"]', 
 4.9, 67, '专业私人管家，服务细致入微，能够全面管理家庭事务。', 'HC202401004', TRUE, 'ACTIVE', 120.00,
 '{"monday": ["08:00-20:00"], "wednesday": ["08:00-20:00"], "friday": ["08:00-20:00"]}'),

(4, '孙护工', '/images/staff/sun1.jpg', '13805678901', 'FEMALE', 48, 6, 
 '["老人护理", "病患护理", "生活照料"]', '["护理员证书", "健康证"]', 
 4.6, 128, '耐心细致的护理员，专业照料老人和病患，深受家属好评。', 'HC202401005', TRUE, 'ACTIVE', 60.00,
 '{"monday": ["全天"], "thursday": ["全天"], "saturday": ["全天"]}'),

(1, '刘育儿嫂', '/images/staff/liu1.jpg', '13806789012', 'FEMALE', 41, 9, 
 '["婴幼儿护理", "早教启蒙", "辅食制作"]', '["育儿嫂证书", "早教证书", "健康证"]', 
 4.8, 95, '专业育儿嫂，擅长婴幼儿护理和早期教育，深受年轻父母喜爱。', 'HC202401006', TRUE, 'ACTIVE', 150.00,
 '{"tuesday": ["全天"], "thursday": ["全天"], "sunday": ["全天"]}');

-- 插入服务区域数据
INSERT INTO housekeeping_service_areas (company_id, area_name, area_code, extra_fee, min_order_amount, delivery_time) VALUES
(1, '朝阳区', 'CY', 0.00, 100.00, 30),
(1, '海淀区', 'HD', 5.00, 120.00, 45),
(1, '东城区', 'DC', 0.00, 100.00, 25),
(2, '西城区', 'XC', 0.00, 100.00, 30),
(2, '丰台区', 'FT', 10.00, 150.00, 60),
(3, '朝阳区', 'CY', 0.00, 200.00, 20),
(3, '顺义区', 'SY', 20.00, 300.00, 90),
(4, '大兴区', 'DX', 15.00, 200.00, 75),
(4, '通州区', 'TZ', 12.00, 180.00, 60),
(5, '东城区', 'DC', 0.00, 80.00, 30),
(5, '西城区', 'XC', 0.00, 80.00, 35);

-- 插入测试预约数据
INSERT INTO housekeeping_bookings (
    booking_no, user_id, company_id, service_type, service_date, service_time, duration,
    contact_name, contact_phone, service_address, special_requirements, estimated_price,
    service_fee, material_fee, total_fee, hourly_rate, service_description, urgent, urgent_fee, status
) VALUES
('HK20250916100001001', 1, 1, '保洁', '2025-09-18', '10:00:00', 3, 
 '张先生', '13800138001', '朝阳区某小区1号楼101室', '需要深度清洁厨房和卫生间', 150.00,
 150.00, 0.00, 150.00, 50.00, '家庭日常保洁服务', FALSE, 0.00, 'PENDING'),

('HK20250916100002001', 1, 2, '家电维修', '2025-09-20', '14:00:00', 2, 
 '李女士', '13800138002', '西城区某小区2号楼202室', '洗衣机不转动，需要检修', 160.00,
 160.00, 0.00, 160.00, 80.00, '家电故障维修', FALSE, 0.00, 'CONFIRMED'),

('HK20250916100003001', 1, 3, '高端保洁', '2025-09-22', '09:00:00', 4, 
 '王总', '13800138003', '朝阳区高档小区3号楼301室', '需要全屋深度保洁，包括地毯清洗', 320.00,
 320.00, 0.00, 320.00, 80.00, '高端家庭保洁服务', FALSE, 0.00, 'COMPLETED');

-- 更新公司订单数量和员工服务次数（基于预约数据）
UPDATE housekeeping_companies SET order_count = order_count + 1 WHERE id IN (1, 2, 3);
UPDATE housekeeping_staff SET service_count = service_count + 1 WHERE id IN (1, 3, 4);

-- 插入家政服务评价数据
INSERT INTO housekeeping_reviews (
    booking_id, user_id, company_id, staff_id, rating, service_quality, punctuality, 
    professionalism, attitude, content, is_anonymous, helpful_count
) VALUES
(3, 1, 3, 4, 4.8, 4.9, 4.8, 4.7, 4.9, 
 '服务非常专业，保洁效果很好，工作人员态度也很好，下次还会选择这家公司。', 
 FALSE, 5);

-- 更新已完成预约的评分
UPDATE housekeeping_bookings SET rating = 4.8, feedback = '服务很满意，工作认真负责' WHERE id = 3;
