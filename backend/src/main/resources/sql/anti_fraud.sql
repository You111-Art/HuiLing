-- ============================================================
-- 反诈宣传模块建表 + 初始数据
-- 执行前请确认数据库为 smartcity
-- ============================================================

-- 1. 诈骗分类表
CREATE TABLE IF NOT EXISTS `fraud_categories` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT,
    `name`        VARCHAR(50) NOT NULL COMMENT '分类名称',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '描述',
    `risk_level`  VARCHAR(20)  DEFAULT 'medium' COMMENT '风险等级: critical/high/medium/low',
    `case_count`  INT          DEFAULT 0 COMMENT '案例数量',
    `sort_order`  INT          DEFAULT 0 COMMENT '排序权重',
    `is_active`   TINYINT(1)   DEFAULT 1,
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='诈骗分类';

-- 分类关键词子表
CREATE TABLE IF NOT EXISTS `fraud_category_keywords` (
    `category_id` BIGINT       NOT NULL,
    `keyword`     VARCHAR(100) NOT NULL,
    KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 防骗技巧表
CREATE TABLE IF NOT EXISTS `fraud_tips` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `title`       VARCHAR(100) NOT NULL COMMENT '技巧标题',
    `category`    VARCHAR(50)  DEFAULT NULL COMMENT '所属分类',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '简要描述',
    `icon`        VARCHAR(20)  DEFAULT NULL COMMENT 'emoji图标',
    `risk_level`  VARCHAR(20)  DEFAULT 'medium',
    `sort_order`  INT          DEFAULT 0,
    `is_active`   TINYINT(1)   DEFAULT 1,
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='防骗技巧';

-- 技巧详情子表
CREATE TABLE IF NOT EXISTS `fraud_tip_details` (
    `tip_id` BIGINT       NOT NULL,
    `detail` VARCHAR(500) NOT NULL,
    KEY `idx_tip_id` (`tip_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 技巧案例子表
CREATE TABLE IF NOT EXISTS `fraud_tip_examples` (
    `tip_id`  BIGINT       NOT NULL,
    `example` VARCHAR(500) NOT NULL,
    KEY `idx_tip_id` (`tip_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 诈骗案例表
CREATE TABLE IF NOT EXISTS `fraud_cases` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `title`       VARCHAR(200) NOT NULL COMMENT '案例标题',
    `fraud_type`  VARCHAR(50)  DEFAULT NULL COMMENT '诈骗类型',
    `type_class`  VARCHAR(30)  DEFAULT NULL COMMENT '类型CSS类名',
    `summary`     VARCHAR(500) DEFAULT NULL COMMENT '案例摘要',
    `amount`      VARCHAR(100) DEFAULT NULL COMMENT '被骗金额描述',
    `location`    VARCHAR(100) DEFAULT NULL COMMENT '发生地点',
    `case_date`   DATE         DEFAULT NULL COMMENT '案例日期',
    `risk_level`  VARCHAR(20)  DEFAULT 'medium',
    `warning`     VARCHAR(500) DEFAULT NULL COMMENT '特别警示',
    `is_active`   TINYINT(1)   DEFAULT 1,
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_fraud_type` (`fraud_type`),
    KEY `idx_risk_level` (`risk_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='诈骗案例';

-- 案例标签子表
CREATE TABLE IF NOT EXISTS `fraud_case_tags` (
    `case_id` BIGINT      NOT NULL,
    `tag`     VARCHAR(50) NOT NULL,
    KEY `idx_case_id` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 案例诈骗过程子表
CREATE TABLE IF NOT EXISTS `fraud_case_process` (
    `case_id`    BIGINT       NOT NULL,
    `step`       VARCHAR(500) NOT NULL,
    `step_order` INT          NOT NULL DEFAULT 0,
    KEY `idx_case_id` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 案例防范措施子表
CREATE TABLE IF NOT EXISTS `fraud_case_prevention` (
    `case_id`       BIGINT       NOT NULL,
    `measure`       VARCHAR(500) NOT NULL,
    `measure_order` INT          NOT NULL DEFAULT 0,
    KEY `idx_case_id` (`case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- ============================================================
-- 初始数据
-- ============================================================

-- 诈骗分类
INSERT INTO `fraud_categories` (`name`, `description`, `risk_level`, `case_count`, `sort_order`) VALUES
('电信诈骗', '通过电话、短信等方式实施的诈骗', 'high',     1256, 8),
('网络诈骗', '利用互联网平台实施的各类诈骗',   'high',     892,  7),
('金融诈骗', '以投资理财为名实施的诈骗活动',   'critical', 678,  6),
('兼职诈骗', '以兼职工作为诱饵的诈骗形式',     'medium',   445,  5),
('购物诈骗', '在网络购物过程中的诈骗行为',     'medium',   789,  4),
('交友诈骗', '以恋爱交友为名实施的诈骗',       'high',     334,  3),
('冒充身份', '冒充特定身份实施的诈骗',         'high',     567,  2),
('养老诈骗', '专门针对老年人的诈骗活动',       'critical', 234,  1);

-- 分类关键词
INSERT INTO `fraud_category_keywords` (`category_id`, `keyword`) VALUES
(1,'冒充公检法'),(1,'中奖通知'),(1,'退款诈骗'),(1,'停机通知'),
(2,'刷单返利'),(2,'虚假购物'),(2,'钓鱼网站'),(2,'恶意链接'),
(3,'虚假理财'),(3,'非法集资'),(3,'炒股群'),(3,'P2P诈骗'),
(4,'刷单兼职'),(4,'打字员'),(4,'代理加盟'),(4,'押金诈骗'),
(5,'低价诱惑'),(5,'先付款'),(5,'虚假商品'),(5,'退款陷阱'),
(6,'杀猪盘'),(6,'网恋投资'),(6,'感情诈骗'),(6,'婚恋陷阱'),
(7,'冒充领导'),(7,'冒充亲友'),(7,'冒充客服'),(7,'身份伪造'),
(8,'养老投资'),(8,'保健品'),(8,'免费体检'),(8,'收藏品');

-- 防骗技巧
INSERT INTO `fraud_tips` (`title`, `category`, `description`, `icon`, `risk_level`, `sort_order`) VALUES
('不轻信陌生电话', '通讯安全', '接到陌生电话声称是公检法、银行等机构时，要保持冷静，不要轻信对方身份', '📞', 'critical', 1),
('不透露个人信息', '信息保护', '不要向陌生人透露身份证号、银行卡号、密码等重要个人信息',               '🔒', 'critical', 2),
('不转账汇款',     '资金安全', '凡是要求转账汇款的都要提高警惕，多方核实后再做决定',                   '💳', 'critical', 3),
('不点击可疑链接', '网络安全', '不要随意点击短信、邮件中的链接，避免手机中毒或信息泄露',               '🔗', 'high',     4),
('警惕网络交友',   '社交防范', '网络交友需谨慎，特别是涉及金钱时要提高警惕',                           '💬', 'high',     5),
('谨慎网络购物',   '购物安全', '网购时选择正规平台，注意商品价格是否异常',                             '🛍️', 'medium',   6);

-- 技巧详情
INSERT INTO `fraud_tip_details` (`tip_id`, `detail`) VALUES
(1,'真实的公检法机关不会通过电话要求转账'),
(1,'银行客服不会索要密码和验证码'),
(1,'遇到此类电话应立即挂断并拨打官方电话核实'),
(1,'记录对方号码并向相关部门举报'),
(2,'身份证号、银行卡号属于敏感信息'),
(2,'密码、验证码等验证信息绝不外泄'),
(2,'社交媒体上避免晒个人信息照片'),
(2,'定期检查个人信息是否被泄露'),
(3,'正规机构不会要求个人转账验证资金'),
(3,'任何投资都存在风险，高收益往往伴随高风险'),
(3,'转账前多方核实对方身份和资质'),
(3,'保留所有交易记录和聊天截图'),
(4,'钓鱼网站外观与正规网站高度相似'),
(4,'恶意链接可能窃取手机中的个人信息'),
(4,'下载APP要通过官方应用商店'),
(4,'开启手机安全软件定期扫描'),
(5,'网友身份难以核实，头像可能是盗用'),
(5,'感情诈骗周期长，容易降低受害人警惕'),
(5,'涉及金钱往来时要格外小心'),
(5,'线下见面要选择公共场所'),
(6,'价格明显低于市场价的商品要警惕'),
(6,'选择有保障的支付方式'),
(6,'保留购物凭证和聊天记录'),
(6,'收货时仔细检查商品');

-- 技巧案例
INSERT INTO `fraud_tip_examples` (`tip_id`, `example`) VALUES
(1,'冒充警察称涉嫌洗钱案件'),
(1,'冒充银行客服说卡被盗刷'),
(1,'冒充快递员说包裹有问题'),
(2,'要求提供银行卡密码'),
(2,'索要手机验证码'),
(2,'要求拍摄身份证照片'),
(3,'要求转账验证账户安全'),
(3,'投资返利需要先交保证金'),
(3,'中奖需要先交税费'),
(4,'虚假银行网站链接'),
(4,'恶意购物网站'),
(4,'山寨APP下载链接'),
(5,'网恋对象推荐投资理财'),
(5,'以各种理由借钱'),
(5,'声称遇到紧急情况需要帮助'),
(6,'超低价奢侈品'),
(6,'要求先付款后发货'),
(6,'以次充好的假冒商品');

-- 诈骗案例
INSERT INTO `fraud_cases` (`title`, `fraud_type`, `type_class`, `summary`, `amount`, `location`, `case_date`, `risk_level`, `warning`) VALUES
('冒充公安局诈骗案',   '电信诈骗', 'telecom',  '犯罪分子冒充公安局民警，谎称受害人涉嫌洗钱案件，要求配合调查并转账验证资金来源', '被骗金额：15万元',   '兰州市城关区', '2024-01-15', 'critical', '此类诈骗手段成熟，受害人往往损失惨重，需要提高警惕'),
('网购退款诈骗案',     '网络诈骗', 'network',  '受害人收到"客服"电话，称其购买的商品有质量问题需要退款，诱导其在虚假网站输入银行卡信息', '被骗金额：3.2万元', '兰州市七里河区', '2024-01-12', 'high',     '钓鱼网站与真实网站高度相似，需要仔细辨别'),
('虚假投资平台诈骗案', '金融诈骗', 'finance',  '犯罪分子通过社交软件推荐"高收益"投资平台，受害人投入资金后发现无法提现',           '被骗金额：8.5万元',  '兰州市安宁区',  '2024-01-10', 'critical', '此类平台常用小额返利建立信任，然后实施大额诈骗'),
('杀猪盘诈骗案',       '交友诈骗', 'romance',  '犯罪分子通过交友软件与受害人建立恋爱关系，然后诱导投资虚假理财产品',               '被骗金额：28万元',   '兰州市西固区',  '2024-01-08', 'critical', '杀猪盘诈骗周期长，感情投入深，损失往往巨大'),
('刷单返利诈骗案',     '兼职诈骗', 'parttime', '犯罪分子以高薪兼职为诱饵，要求受害人刷单垫付资金，承诺返还本金和佣金',             '被骗金额：1.8万元',  '兰州市榆中县',  '2024-01-05', 'medium',   '刷单诈骗常用小额返利建立信任，然后要求大额垫付'),
('冒充领导诈骗案',     '冒充身份', 'identity', '犯罪分子冒充单位领导身份，以紧急事务为由要求下属转账',                             '被骗金额：5.6万元',  '兰州市红古区',  '2024-01-03', 'high',     '骗子往往掌握单位内部信息，冒充更加逼真'),
('虚假中奖通知诈骗案', '电信诈骗', 'telecom',  '受害人收到短信称中奖，需要缴纳税费才能领取奖金，最终被骗取手续费',                 '被骗金额：1.8万元',  '兰州市榆中县',  '2024-01-18', 'high',     '此类诈骗利用人们贪便宜心理，要保持理性'),
('医保卡异常诈骗案',   '电信诈骗', 'telecom',  '犯罪分子冒充医保部门工作人员，称受害人医保卡异常，需要验证身份信息',               '被骗金额：5.6万元',  '兰州市城关区',  '2024-01-20', 'critical', '此类诈骗环环相扣，要提高防范意识'),
('刷单返利诈骗案2',    '网络诈骗', 'network',  '受害人被拉入刷单群，初期确实获得返利，后来要求垫付大额资金后无法提现',             '被骗金额：4.2万元',  '兰州市安宁区',  '2024-01-16', 'high',     '此类诈骗利用小利建立信任，然后骗取大额资金'),
('虚假贷款诈骗案',     '网络诈骗', 'network',  '受害人在网上申请贷款，被要求先缴纳保证金、解冻费等各种费用',                       '被骗金额：2.3万元',  '兰州市七里河区','2024-01-14', 'medium',   '急需用钱时要保持理性，不要被骗子利用'),
('虚假股票群诈骗案',   '金融诈骗', 'finance',  '受害人被拉入股票交流群，跟随"专家"在虚假平台投资，最终无法提现',                   '被骗金额：12.8万元', '兰州市西固区',  '2024-01-11', 'critical', '此类诈骗常用托儿营造盈利假象，要保持警惕'),
('虚假理财产品诈骗案', '金融诈骗', 'finance',  '犯罪分子冒充银行工作人员推销高收益理财产品，实际是非法集资',                       '被骗金额：25万元',   '兰州市城关区',  '2024-01-09', 'critical', '正规银行不会电话推销高收益产品'),
('网络交友借钱诈骗案', '交友诈骗', 'romance',  '受害人在交友软件认识异性，建立感情后对方以各种理由借钱不还',                       '被骗金额：6.8万元',  '兰州市安宁区',  '2024-01-13', 'high',     '感情骗子往往长期培养感情后实施诈骗'),
('打字员兼职诈骗案',   '兼职诈骗', 'parttime', '受害人看到打字员兼职广告，被要求先缴纳会员费才能接任务',                           '被骗金额：800元',    '兰州市榆中县',  '2024-01-17', 'medium',   '此类诈骗金额虽小但受害人众多'),
('代理加盟诈骗案',     '兼职诈骗', 'parttime', '受害人被骗加盟某品牌代理，缴纳加盟费后发现产品质量差且无法退费',                   '被骗金额：3.5万元',  '兰州市七里河区','2024-01-19', 'high',     '正规代理通常有完善的培训和支持体系');

-- 案例标签
INSERT INTO `fraud_case_tags` (`case_id`, `tag`) VALUES
(1,'冒充公检法'),(1,'转账验证'),
(2,'网购退款'),(2,'虚假网站'),
(3,'投资理财'),(3,'无法提现'),
(4,'网络交友'),(4,'感情诈骗'),(4,'投资理财'),
(5,'刷单兼职'),(5,'垫付资金'),
(6,'冒充领导'),(6,'紧急转账'),
(7,'中奖通知'),(7,'缴费领奖'),
(8,'医保异常'),(8,'身份验证'),
(9,'刷单返利'),(9,'垫付资金'),
(10,'网络贷款'),(10,'预付费用'),
(11,'股票投资'),(11,'专家指导'),
(12,'理财产品'),(12,'高收益'),
(13,'网络交友'),(13,'借钱不还'),
(14,'打字兼职'),(14,'会员费'),
(15,'代理加盟'),(15,'加盟费');

-- 案例诈骗过程
INSERT INTO `fraud_case_process` (`case_id`, `step`, `step_order`) VALUES
(1,'1. 接到自称"公安局民警"的电话',0),(1,'2. 对方声称受害人身份信息被盗用，涉嫌洗钱案件',1),(1,'3. 要求受害人配合调查，转账验证资金来源',2),(1,'4. 提供虚假的"安全账户"进行转账',3),(1,'5. 受害人转账后发现被骗',4),
(2,'1. 接到自称购物平台客服的电话',0),(2,'2. 称商品有质量问题，需要办理退款',1),(2,'3. 发送虚假退款链接要求填写信息',2),(2,'4. 受害人在钓鱼网站输入银行卡信息',3),(2,'5. 银行卡被盗刷',4),
(3,'1. 在微信群中有人推荐投资平台',0),(3,'2. 声称日收益率可达10%以上',1),(3,'3. 初期小额投资确实可以提现',2),(3,'4. 诱导受害人加大投资金额',3),(3,'5. 大额投资后平台无法提现',4),
(4,'1. 在交友软件认识"成功人士"',0),(4,'2. 对方主动示好，建立恋爱关系',1),(4,'3. 分享投资心得，声称收益丰厚',2),(4,'4. 诱导受害人在指定平台投资',3),(4,'5. 受害人投入积蓄后无法提现',4),
(5,'1. 在网上看到高薪刷单兼职广告',0),(5,'2. 联系后被要求先完成小额任务',1),(5,'3. 前几次确实返还本金和佣金',2),(5,'4. 后续任务要求垫付更多资金',3),(5,'5. 垫付后客服失联，无法联系',4),
(6,'1. 收到领导微信好友申请',0),(6,'2. 对方头像和昵称与真实领导一致',1),(6,'3. 以出差在外、手机没电为由要求代付款',2),(6,'4. 声称有紧急业务需要转账',3),(6,'5. 受害人转账后发现被骗',4);

-- 案例防范措施
INSERT INTO `fraud_case_prevention` (`case_id`, `measure`, `measure_order`) VALUES
(1,'公检法机关不会通过电话办案',0),(1,'不存在所谓的"安全账户"',1),(1,'遇到此类电话立即挂断',2),(1,'可拨打110或相关部门官方电话核实',3),
(2,'正规退款不需要提供银行卡密码',0),(2,'退款应通过官方平台进行',1),(2,'不要点击陌生链接',2),(2,'接到此类电话主动联系官方客服确认',3),
(3,'高收益必然伴随高风险',0),(3,'正规投资平台需要相关资质',1),(3,'不要相信群友的投资推荐',2),(3,'投资前要充分了解风险',3),
(4,'网络交友需要谨慎核实身份',0),(4,'不要轻易相信网友的投资建议',1),(4,'涉及金钱往来要格外小心',2),(4,'保持理性，不要被感情冲昏头脑',3),
(5,'正规兼职不需要垫付资金',0),(5,'刷单本身就是违法行为',1),(5,'不要相信高薪轻松的工作',2),(5,'选择兼职要通过正规渠道',3),
(6,'涉及转账要电话确认',0),(6,'不要仅凭微信头像判断身份',1),(6,'谨慎处理紧急转账要求',2),(6,'建立严格的财务审批制度',3);
