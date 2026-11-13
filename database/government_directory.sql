CREATE TABLE IF NOT EXISTS government_directory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category VARCHAR(8) NOT NULL,
    name VARCHAR(120) NOT NULL,
    service VARCHAR(200) NOT NULL,
    phone VARCHAR(16) NOT NULL,
    source VARCHAR(200) NOT NULL,
    url VARCHAR(1000) NOT NULL,
    updated DATE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 一次性迁移原小程序的两条联系人记录。
INSERT INTO government_directory (id,category,name,service,phone,source,url,updated) VALUES
(1, '部门', '定西市安定区市场监督管理局', '市场监管业务系统咨询', '0932-5930307', '甘肃政务服务网《市场监管服务联系方式》', 'https://zwfw.gansu.gov.cn/fzlm/scjgzw/art/2022/art_a946f2f4132c4b1ebc9592cb78800bbd.html', '2026-11-13'),
(2, '窗口', '安定区政务服务大厅二楼1号窗口', '社会保障卡申领 · 安定区人力资源和社会保障局', '0932-8224928', '甘肃政务服务网《社会保障卡申领》', 'https://zwfw.gansu.gov.cn/szgs/bszn/index.do?taskCode=11621102013935382H4002014010001&taskHandleItem=11621102013935382H400201401000101', '2026-11-13')
ON DUPLICATE KEY UPDATE id=government_directory.id;
