-- 智慧城市小程序初始化数据脚本
USE smartcity;

-- 插入示例用户数据
INSERT INTO users (openid, unionid, nickname, avatar, gender, phone, email, real_name, address, city, province, country, language, status, points, level, last_login_at, login_count) VALUES
('test_openid_001', NULL, '张三', 'https://thirdwx.qlogo.cn/mmopen/test1.jpg', 1, '13800138001', 'zhangsan@example.com', '张三', '兰州市城关区某小区1号楼101室', '兰州市', '甘肃省', '中国', 'zh_CN', 1, 100, 1, NOW(), 5),
('test_openid_002', NULL, '李四', 'https://thirdwx.qlogo.cn/mmopen/test2.jpg', 2, '13800138002', 'lisi@example.com', '李四', '兰州市七里河区某小区2号楼201室', '兰州市', '甘肃省', '中国', 'zh_CN', 1, 200, 2, NOW(), 10),
('test_openid_003', NULL, '王五', 'https://thirdwx.qlogo.cn/mmopen/test3.jpg', 1, '13800138003', 'wangwu@example.com', '王五', '兰州市安宁区某小区3号楼301室', '兰州市', '甘肃省', '中国', 'zh_CN', 1, 50, 1, NOW(), 3),
('test_openid_004', NULL, '赵六', 'https://thirdwx.qlogo.cn/mmopen/test4.jpg', 2, '13800138004', NULL, NULL, NULL, '兰州市', '甘肃省', '中国', 'zh_CN', 1, 0, 1, NOW(), 1),
('test_openid_005', NULL, '钱七', 'https://thirdwx.qlogo.cn/mmopen/test5.jpg', 0, NULL, NULL, NULL, NULL, '兰州市', '甘肃省', '中国', 'zh_CN', 1, 10, 1, NOW(), 2);

-- 插入养老机构数据
INSERT INTO elderly_institutions (name, type, address, phone, contact_person, description, rating, bed_count, available_beds, price_range, medical_services, rehabilitation_services, meal_services, entertainment_services, operating_hours, status) VALUES
('阳光老年公寓', '综合型', '兰州市城关区康乐路123号', '0931-1234567', '张经理', '专业的综合型养老机构，提供全方位的养老服务', 4.8, 200, 15, '3500-6000元/月', true, true, true, true, '24小时', 'AVAILABLE'),
('康宁养老中心', '医养结合', '兰州市七里河区健康大道456号', '0931-2345678', '李经理', '医养结合的专业养老中心，提供专业医疗护理', 4.6, 150, 8, '4000-7000元/月', true, true, true, false, '24小时', 'AVAILABLE'),
('幸福晚年之家', '社区型', '兰州市安宁区幸福路789号', '0931-3456789', '王经理', '温馨的社区型养老机构，让老人感受家的温暖', 4.7, 100, 12, '2800-4500元/月', false, true, true, true, '06:00-22:00', 'AVAILABLE');

-- 插入机构特色数据
INSERT INTO institution_features (institution_id, feature) VALUES
(1, '24小时医护服务'), (1, '营养配餐'), (1, '康复理疗'), (1, '文娱活动'),
(2, '专业医疗团队'), (2, '康复训练'), (2, '心理疏导'), (2, '家属探视'),
(3, '社区融入'), (3, '日间照料'), (3, '文化娱乐'), (3, '健康管理');

-- 插入机构图片数据
INSERT INTO institution_images (institution_id, image_url) VALUES
(1, '/images/institutions/yangguang1.jpg'), (1, '/images/institutions/yangguang2.jpg'),
(2, '/images/institutions/kangning1.jpg'), (2, '/images/institutions/kangning2.jpg'),
(3, '/images/institutions/xingfu1.jpg'), (3, '/images/institutions/xingfu2.jpg');

-- 插入养老服务预约数据
INSERT INTO elderly_appointments (appointment_no, user_id, service_type, institution_id, institution_name, appointment_date, appointment_time, applicant_name, applicant_phone, applicant_address, elder_name, elder_age, elder_gender, elder_health_status, remark, status) VALUES
('YL20240915100001001', 1, '机构养老', 1, '阳光老年公寓', '2024-09-15', '10:00:00', '张三', '13800138001', '兰州市城关区某小区1号楼101室', '张老爷子', 75, 'MALE', '身体健康', '希望能提供专业的护理服务', 'PENDING'),
('YL20240920140002002', 2, '医养结合', 2, '康宁养老中心', '2024-09-20', '14:00:00', '李四', '13800138002', '兰州市七里河区某小区2号楼201室', '李奶奶', 80, 'FEMALE', '有慢性病', '需要医疗护理', 'CONFIRMED'),
('YL20240925090003003', 3, '社区养老', 3, '幸福晚年之家', '2024-09-25', '09:00:00', '王五', '13800138003', '兰州市安宁区某小区3号楼301室', '王大爷', 70, 'MALE', '行动不便', '希望就近照料', 'PENDING'),
('YL20240918110004004', 1, '居家养老', 1, '阳光老年公寓', '2024-09-18', '11:00:00', '张三', '13800138001', '兰州市城关区某小区1号楼101室', '张奶奶', 78, 'FEMALE', '轻度失能', '需要生活照料', 'CONFIRMED'),
('YL20240922150005005', 2, '机构养老', 2, '康宁养老中心', '2024-09-22', '15:00:00', '李四', '13800138002', '兰州市七里河区某小区2号楼201室', '李老爷子', 82, 'MALE', '中度失能', '需要专业护理', 'COMPLETED'),
('YL20240928080006006', 4, '社区养老', 3, '幸福晚年之家', '2024-09-28', '08:00:00', '赵六', '13800138004', '兰州市西固区新城小区', '赵大妈', 73, 'FEMALE', '身体健康', '希望参与社区活动', 'PENDING'),
('YL20240910134007007', 5, '医养结合', 2, '康宁养老中心', '2024-09-10', '13:40:00', '钱七', '13800138005', '兰州市红古区阳光家园', '钱老太', 85, 'FEMALE', '重度失能', '需要全天候护理', 'CANCELLED');

-- 插入家政公司数据
INSERT INTO housekeeping_companies (name, contact_person, phone, work_time, address, rating, order_count, description, status, verified) VALUES
('阳光家政', '张经理', '13812345678', '周一至周日 8:00-20:00', '智慧城市小区东门200米', 4.8, 2568, '专业提供家庭保洁、月嫂、育儿嫂等多种家政服务，拥有10年服务经验，持证上岗，安全可靠。', 'ACTIVE', true),
('家和万事兴家政', '李经理', '13987654321', '周一至周六 8:30-19:30', '智慧城市商业广场B座302室', 4.6, 1897, '提供全方位家政服务，专注于高品质家庭服务，所有员工均经过严格筛选和培训，服务有保障。', 'ACTIVE', true),
('金牌管家', '王总监', '13500123456', '全年无休 7:00-21:00', '智慧城市科技园3号楼1单元101', 4.9, 1256, '高端家政服务提供商，专业私人管家、高端保洁、宠物护理等服务，服务品质卓越。', 'ACTIVE', true),
('温馨家园', '刘女士', '13611223344', '周一至周日 8:00-18:00', '智慧城市新区民生大厦15楼', 4.5, 986, '专注于母婴护理、老人照护服务，拥有专业的护理团队和丰富的服务经验。', 'ACTIVE', true),
('便民家政', '陈师傅', '13799887766', '周一至周日 9:00-17:00', '智慧城市老城区建设路88号', 4.2, 743, '提供基础家政服务，价格实惠，服务贴心，是普通家庭的理想选择。', 'ACTIVE', false);

-- 插入家政公司服务数据
INSERT INTO company_services (company_id, service) VALUES
(1, '家庭保洁'), (1, '月嫂服务'), (1, '育儿嫂'), (1, '老人陪护'), (1, '钟点工'),
(2, '深度清洁'), (2, '家电清洗'), (2, '搬家服务'), (2, '收纳整理'), (2, '宠物照护'),
(3, '日常保洁'), (3, '病人护理'), (3, '家庭烹饪'), (3, '衣物洗护'), (3, '园艺服务');

-- 插入家政公司图片数据
INSERT INTO company_images (company_id, image_url) VALUES
(1, '/images/companies/yangguang_company1.jpg'), (1, '/images/companies/yangguang_company2.jpg'),
(2, '/images/companies/jiahewan_company1.jpg'), (2, '/images/companies/jiahewan_company2.jpg'),
(3, '/images/companies/wenxin_company1.jpg'), (3, '/images/companies/wenxin_company2.jpg');

-- 插入家政服务预约数据
INSERT INTO housekeeping_bookings (user_id, company_id, service_type, service_date, service_time, duration, contact_name, contact_phone, service_address, special_requirements, estimated_price, status, payment_status) VALUES
(1, 1, '家庭保洁', '2024-09-10', '09:00:00', 4, '张三', '13800138001', '兰州市城关区某小区1号楼101室', '需要深度清洁', 200.00, 'PENDING', 'UNPAID'),
(2, 2, '月嫂服务', '2024-09-15', '08:00:00', 24, '李四', '13800138002', '兰州市七里河区某小区2号楼201室', '产后护理', 8000.00, 'CONFIRMED', 'PAID'),
(3, 3, '老人陪护', '2024-09-20', '10:00:00', 8, '王五', '13800138003', '兰州市安宁区某小区3号楼301室', '需要专业护理', 600.00, 'PENDING', 'UNPAID');

-- 插入快递包裹数据
INSERT INTO express_packages (user_id, tracking_number, company_code, company_name, sender_name, receiver_name, receiver_phone, receiver_address, status, status_text, current_location, last_update) VALUES
(1, 'SF1234567890123', 'SF', '顺丰速运', '张三', '李四', '13800138002', '兰州市城关区智慧城市小区1号楼101室', 'IN_TRANSIT', '运输中', '兰州分拣中心', NOW()),
(1, 'YTO9876543210987', 'YTO', '圆通速递', '王五', '张三', '13800138001', '兰州市七里河区幸福小区2号楼201室', 'OUT_FOR_DELIVERY', '派送中', '兰州七里河营业点', NOW()),
(2, 'ZTO5555666677778', 'ZTO', '中通快递', '赵六', '李四', '13800138002', '兰州市安宁区阳光小区3号楼301室', 'DELIVERED', '已签收', '兰州安宁营业点', NOW()),
(3, 'EMS1111222233334', 'EMS', '中国邮政', '钱七', '王五', '13800138003', '兰州市城关区新区小区4号楼401室', 'PENDING', '已收件', '北京邮政处理中心', NOW());

-- 插入快递跟踪记录
INSERT INTO express_tracks (package_id, tracking_number, track_time, location, status, operator, remark) VALUES
(1, 'SF1234567890123', DATE_SUB(NOW(), INTERVAL 2 DAY), '深圳宝安分拣中心', '已收件', '张师傅', '快件已从寄件网点发出'),
(1, 'SF1234567890123', DATE_SUB(NOW(), INTERVAL 1 DAY), '西安中转场', '运输中', '李师傅', '快件已到达中转场'),
(1, 'SF1234567890123', NOW(), '兰州分拣中心', '运输中', '王师傅', '快件正在分拣中'),
(2, 'YTO9876543210987', DATE_SUB(NOW(), INTERVAL 1 DAY), '上海青浦分拣中心', '已收件', '陈师傅', '快件已收件'),
(2, 'YTO9876543210987', NOW(), '兰州七里河营业点', '派送中', '刘师傅', '快件正在派送中，请保持电话畅通'),
(3, 'ZTO5555666677778', DATE_SUB(NOW(), INTERVAL 2 DAY), '广州白云分拣中心', '已收件', '黄师傅', '快件已收件'),
(3, 'ZTO5555666677778', DATE_SUB(NOW(), INTERVAL 1 DAY), '兰州安宁营业点', '派送中', '吴师傅', '快件正在派送'),
(3, 'ZTO5555666677778', NOW(), '兰州安宁营业点', '已签收', '吴师傅', '快件已由本人签收');

-- 插入招聘职位数据
INSERT INTO recruitment_jobs (title, company, salary_range, location, experience, education, job_type, category, description, contact_person, contact_phone, urgent, verified, status, view_count, apply_count, publish_time) VALUES
('前端开发工程师', '智慧科技有限公司', '8000-15000', '兰州市城关区', '1-3年', '本科', 'FULL_TIME', 'IT互联网', '负责前端页面开发，熟悉Vue.js、React等框架', '张经理', '138****8888', false, true, 'ACTIVE', 156, 23, NOW()),
('销售代表', '阳光贸易公司', '5000-10000', '兰州市七里河区', '不限', '大专', 'FULL_TIME', '销售', '负责产品销售，维护客户关系', '李经理', '139****7777', true, true, 'ACTIVE', 89, 15, NOW()),
('兼职服务员', '美食餐厅', '20-25/小时', '兰州市安宁区', '不限', '不限', 'PART_TIME', '餐饮服务', '负责餐厅服务工作，工作时间灵活', '王经理', '137****6666', false, false, 'ACTIVE', 67, 8, NOW()),
('Java开发工程师', '创新软件公司', '10000-18000', '兰州市城关区', '3-5年', '本科', 'FULL_TIME', 'IT互联网', '负责后端系统开发，熟悉Spring Boot、MySQL等技术', '刘经理', '135****5555', true, true, 'ACTIVE', 234, 45, NOW()),
('市场专员', '广告传媒公司', '4000-8000', '兰州市七里河区', '1-2年', '大专', 'FULL_TIME', '市场营销', '负责市场推广活动策划和执行', '陈经理', '136****4444', false, true, 'ACTIVE', 123, 18, NOW());

-- 插入职位要求数据
INSERT INTO job_requirements (job_id, requirement) VALUES
(1, '熟练掌握HTML、CSS、JavaScript'), (1, '熟悉Vue.js或React框架'), (1, '有移动端开发经验优先'),
(2, '具备良好的沟通能力'), (2, '有销售经验者优先'), (2, '能承受一定工作压力'),
(3, '服务态度好'), (3, '工作认真负责'), (3, '有餐饮服务经验优先'),
(4, '精通Java编程语言'), (4, '熟悉Spring Boot框架'), (4, '有微服务开发经验'),
(5, '熟悉市场营销理论'), (5, '有活动策划经验'), (5, '具备创新思维');

-- 插入职位福利数据
INSERT INTO job_benefits (job_id, benefit) VALUES
(1, '五险一金'), (1, '年终奖金'), (1, '带薪年假'), (1, '技能培训'),
(2, '底薪+提成'), (2, '业绩奖金'), (2, '团队旅游'), (2, '弹性工作'),
(3, '包工作餐'), (3, '节日福利'), (3, '工作时间灵活'),
(4, '六险一金'), (4, '股票期权'), (4, '免费健身'), (4, '技术培训'),
(5, '五险一金'), (5, '项目奖金'), (5, '培训机会'), (5, '职业发展');

-- 插入公司信息数据
INSERT INTO company_info (job_id, info_key, info_value) VALUES
(1, '公司规模', '100-500人'), (1, '融资阶段', 'B轮'), (1, '行业', '互联网'),
(2, '公司规模', '50-100人'), (2, '成立时间', '2015年'), (2, '行业', '贸易'),
(3, '公司规模', '20-50人'), (3, '成立时间', '2018年'), (3, '行业', '餐饮'),
(4, '公司规模', '200-500人'), (4, '融资阶段', 'C轮'), (4, '行业', '软件开发'),
(5, '公司规模', '30-100人'), (5, '成立时间', '2016年'), (5, '行业', '广告传媒');

-- 插入新闻数据
INSERT INTO news (title, summary, content, image, category, author, status, important, view_count, like_count, comment_count, publish_time) VALUES
('数字化惠民民生服务动态', '为推进数字化惠民服务，政府发布了一系列新政策，涵盖智慧医疗、智慧教育、智慧交通等多个领域', '<p>近日，市政府发布了《关于加快推进数字化惠民服务的实施意见》，明确提出要在2024年底前，基本建成覆盖全市的数字化惠民服务体系。</p><h3>主要内容</h3><p>该体系将包括以下几个方面：</p><ul><li><strong>智慧医疗：</strong>建设统一的医疗健康信息平台，实现医疗资源共享和远程医疗服务。</li><li><strong>智慧教育：</strong>推进教育信息化建设，提供在线教育和数字化学习资源。</li><li><strong>智慧交通：</strong>建设智能交通管理系统，提供实时交通信息和出行服务。</li><li><strong>智慧政务：</strong>完善政务服务平台，实现更多事项"一网通办"。</li></ul>', '/images/news/news1.jpg', 'policy', '市政府办公室', 'PUBLISHED', true, 1256, 89, 23, NOW()),
('智慧城市建设新政策发布', '涵盖数字化转型、智能交通等多个领域，将为市民生活带来更多便利', '<p>智慧城市建设是推动城市现代化发展的重要举措。新政策明确了智慧城市建设的总体目标、重点任务和保障措施，将通过数字化转型、智能交通、智慧环保等方面的建设，提升城市治理水平和市民生活质量。</p><h3>重点建设内容</h3><ul><li>数字化基础设施建设</li><li>智能交通系统升级</li><li>环保监测网络完善</li><li>公共服务数字化改造</li></ul>', '/images/news/news2.jpg', 'city', '城市规划局', 'PUBLISHED', false, 987, 67, 15, NOW()),
('便民服务平台功能升级', '新增在线预约、智能客服等功能，提升用户体验', '<p>为了更好地服务市民，便民服务平台进行了全面升级。新版本增加了在线预约、智能客服、移动支付等功能，支持更多政务服务事项的在线办理，让市民享受"一网通办"的便利。</p><h3>新增功能</h3><ul><li>在线预约系统</li><li>智能客服机器人</li><li>移动支付接入</li><li>服务进度查询</li></ul>', '/images/news/news3.jpg', 'service', '数字政务中心', 'PUBLISHED', false, 756, 45, 8, NOW()),
('养老服务体系建设取得新进展', '全市新增养老床位2000张，服务质量显著提升', '<p>今年以来，我市加大养老服务体系建设力度，新增各类养老床位2000张，养老服务质量和水平显著提升。目前全市共有养老机构120家，床位总数达到1.5万张。</p><h3>主要成果</h3><ul><li>新建养老机构15家</li><li>改造提升现有机构30家</li><li>培训养老护理员500人</li><li>建立医养结合服务点50个</li></ul>', '/images/news/news4.jpg', 'elderly', '民政局', 'PUBLISHED', true, 892, 56, 12, NOW()),
('家政服务行业规范化发展', '出台家政服务标准，提升服务质量和从业人员素质', '<p>为规范家政服务行业发展，提升服务质量，市商务局联合相关部门出台了《家政服务行业标准》，对家政服务企业资质、服务流程、人员培训等方面提出明确要求。</p><h3>标准内容</h3><ul><li>企业资质认证标准</li><li>服务人员培训要求</li><li>服务质量评价体系</li><li>投诉处理机制</li></ul>', '/images/news/news5.jpg', 'housekeeping', '商务局', 'PUBLISHED', false, 634, 38, 6, NOW());

-- 插入新闻图片数据
INSERT INTO news_images (news_id, image_url) VALUES
(1, '/images/news/news1_detail1.jpg'), (1, '/images/news/news1_detail2.jpg'),
(2, '/images/news/news2_detail1.jpg'), (2, '/images/news/news2_detail2.jpg'),
(3, '/images/news/news3_detail1.jpg'), (3, '/images/news/news3_detail2.jpg'),
(4, '/images/news/news4_detail1.jpg'), (4, '/images/news/news4_detail2.jpg'),
(5, '/images/news/news5_detail1.jpg'), (5, '/images/news/news5_detail2.jpg');

-- 插入新闻标签数据
INSERT INTO news_tags (news_id, tag) VALUES
(1, '数字化'), (1, '惠民服务'), (1, '智慧医疗'), (1, '智慧教育'),
(2, '智慧城市'), (2, '数字化转型'), (2, '智能交通'), (2, '城市建设'),
(3, '便民服务'), (3, '在线预约'), (3, '智能客服'), (3, '一网通办'),
(4, '养老服务'), (4, '养老机构'), (4, '医养结合'), (4, '护理员培训'),
(5, '家政服务'), (5, '行业标准'), (5, '服务质量'), (5, '人员培训');

-- 插入新闻点赞数据
INSERT INTO news_likes (user_id, news_id) VALUES
(1, 1), (1, 2), (1, 4),
(2, 1), (2, 3), (2, 5),
(3, 2), (3, 4), (3, 5);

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

-- 插入轮播图测试数据
INSERT INTO town_culture_banners (title, subtitle, image, link_type, target_id, description, background_color, text_color, position, status, sort_order, start_time, end_time) VALUES
('美丽桃花镇', '春暖花开，桃花满园', '/images/banner/taohuan-banner.jpg', 'town', 1, '桃花镇是以桃花文化闻名的美丽乡镇，每年春季桃花盛开，吸引众多游客前来观赏。', '#FF69B4', '#FFFFFF', 'center', 'ACTIVE', 100, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('古韵文化街', '千年古镇，文化传承', '/images/banner/guyun-banner.jpg', 'attraction', 2, '明清古街保存完好的古建筑群，青石板路、古色古香的店铺，展现了古镇的历史风貌。', '#8B4513', '#FFFFFF', 'left', 'ACTIVE', 90, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('绿水有机茶', '高山云雾，香茗飘香', '/images/banner/tea-banner.jpg', 'specialty', 3, '绿水镇有机茶叶生长在海拔800米以上的高山茶园，云雾缭绕，茶叶品质优良。', '#228B22', '#FFFFFF', 'right', 'ACTIVE', 80, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('森林公园探秘', '天然氧吧，生态之旅', '/images/banner/forest-banner.jpg', 'attraction', 4, '原始森林保护区，空气清新，负氧离子含量高，是天然的氧吧。', '#006400', '#FFFFFF', 'center', 'ACTIVE', 70, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('乡村振兴成果展', '美丽乡村，幸福生活', '/images/banner/village-banner.jpg', 'external', NULL, '展示乡村振兴建设成果，美丽乡村新面貌。', '#4682B4', '#FFFFFF', 'center', 'ACTIVE', 60, '2024-01-01 00:00:00', '2024-12-31 23:59:59');

-- 插入用户反馈示例数据
INSERT INTO user_feedback (user_id, feedback_type, content, contact_info, images, status, priority, admin_reply, admin_id, processed_at, resolved_at, rating, tags, source, device_info, version) VALUES
(1, 'BUG', '小程序在点击"我的预约"时偶尔会出现白屏现象，需要重新打开才能正常使用。', '13800138001', '["https://example.com/screenshot1.jpg"]', 'RESOLVED', 'HIGH', '感谢您的反馈！我们已经修复了这个问题，请更新到最新版本。如果还有问题请随时联系我们。', 1, '2025-01-15 10:30:00', '2025-01-16 14:20:00', 5, '白屏,预约,修复', 'miniprogram', 'iOS WeChat/8.0.32 | iPhone 13 | 微信8.0.32', '1.0.0'),
(2, 'SUGGESTION', '希望能增加夜间模式，保护用户眼睛，特别是晚上使用时会比较刺眼。', '13800138002', NULL, 'PROCESSING', 'MEDIUM', '您的建议很好！我们正在开发夜间模式功能，预计下个版本会上线。', 1, '2025-01-14 16:45:00', NULL, NULL, '夜间模式,用户体验', 'miniprogram', 'Android WeChat/8.0.30 | Xiaomi Mi 11 | 微信8.0.30', '1.0.0'),
(3, 'COMPLAINT', '家政服务预约后，服务人员没有按时到达，也没有提前通知，影响了我的时间安排。', 'wangwu@example.com', NULL, 'RESOLVED', 'HIGH', '非常抱歉给您带来的不便！我们已经联系了该服务人员，并对其进行了培训。同时我们会加强服务监管，避免此类情况再次发生。', 2, '2025-01-13 09:20:00', '2025-01-13 15:30:00', 3, '家政服务,迟到,服务质量', 'miniprogram', 'iOS WeChat/8.0.32 | iPhone 12 | 微信8.0.32', '1.0.0'),
(4, 'OTHER', '建议在首页增加天气信息显示，这样用户可以更方便地了解当天天气情况。', NULL, NULL, 'PENDING', 'LOW', NULL, NULL, NULL, NULL, NULL, '天气,首页,便民', 'miniprogram', 'Android WeChat/8.0.28 | Huawei P40 | 微信8.0.28', '1.0.0'),
(1, 'BUG', '支付功能在某些情况下会卡住，显示"支付处理中"但实际没有跳转到支付页面。', '13800138001', '["https://example.com/payment_bug1.jpg", "https://example.com/payment_bug2.jpg"]', 'PROCESSING', 'URGENT', '我们已经收到您的反馈，正在紧急处理这个支付问题。请您暂时使用其他支付方式，我们会尽快修复。', 2, '2025-01-16 11:15:00', NULL, NULL, '支付,卡顿,紧急', 'miniprogram', 'iOS WeChat/8.0.32 | iPhone 13 | 微信8.0.32', '1.0.0');
