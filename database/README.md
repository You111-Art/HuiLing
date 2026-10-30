# 智慧城市小程序数据库设计文档

## 数据库概述

智慧城市小程序数据库采用MySQL 8.0设计，基于Spring Boot JPA实体类自动生成表结构，包含用户管理、养老服务、家政服务、快递查询、招聘信息、新闻资讯等核心功能模块。

## 数据库信息

- **数据库名称**: smartcity
- **字符集**: utf8mb4
- **排序规则**: utf8mb4_unicode_ci
- **存储引擎**: InnoDB

## 表结构设计

### 1. 用户管理模块

#### users - 用户表
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 用户ID（主键）|
| openid | VARCHAR(100) | 微信openid（唯一）|
| nickname | VARCHAR(50) | 用户昵称 |
| phone | VARCHAR(20) | 手机号 |
| real_name | VARCHAR(50) | 真实姓名 |
| status | INT | 状态：0-禁用，1-正常 |

### 2. 养老服务模块

#### elderly_institutions - 养老机构表
- 存储养老机构基本信息
- 包含评分、床位数、服务类型等

#### institution_features - 机构特色表
- 存储机构特色服务（一对多关系）

#### institution_images - 机构图片表
- 存储机构图片URL（一对多关系）

#### elderly_appointments - 养老服务预约表
- 存储用户预约信息
- 关联用户和机构

### 3. 家政服务模块

#### housekeeping_companies - 家政公司表
- 存储家政公司基本信息
- 包含评分、订单数、认证状态等

#### company_services - 家政公司服务表
- 存储公司提供的服务项目

#### company_images - 家政公司图片表
- 存储公司图片URL

#### housekeeping_bookings - 家政服务预约表
- 存储家政服务预约信息
- 包含支付状态、服务评价等

### 4. 快递查询模块

#### express_packages - 快递包裹表
- 存储快递包裹基本信息
- 包含寄件人、收件人、状态等

#### express_tracks - 快递跟踪记录表
- 存储快递跟踪历史记录
- 关联包裹表

### 5. 招聘信息模块

#### recruitment_jobs - 招聘职位表
- 存储职位基本信息
- 包含薪资、地点、要求等

#### job_requirements - 职位要求表
- 存储职位具体要求

#### job_benefits - 职位福利表
- 存储职位福利待遇

#### company_info - 公司信息表
- 存储公司详细信息（键值对）

### 6. 新闻资讯模块

#### news - 新闻资讯表
- 存储新闻基本信息
- 包含浏览量、点赞数等

#### news_images - 新闻图片表
- 存储新闻相关图片

#### news_tags - 新闻标签表
- 存储新闻标签

#### news_likes - 新闻点赞表
- 存储用户点赞记录

## 部署说明

### 1. 环境要求
- MySQL 8.0+
- 磁盘空间：至少1GB

### 2. 部署步骤

#### 方式一：使用完整部署脚本
```bash
mysql -u root -p < deploy.sql
```

#### 方式二：分步执行
```bash
# 1. 创建数据库和表结构
mysql -u root -p < create_database.sql

# 2. 插入初始化数据
mysql -u root -p < init_data.sql
```

### 3. 验证部署
```sql
-- 连接数据库
USE smartcity;

-- 查看表列表
SHOW TABLES;

-- 查看数据统计
SELECT 
    'users' as table_name, COUNT(*) as count FROM users
UNION ALL
SELECT 'elderly_institutions', COUNT(*) FROM elderly_institutions
UNION ALL
SELECT 'housekeeping_companies', COUNT(*) FROM housekeeping_companies
UNION ALL
SELECT 'recruitment_jobs', COUNT(*) FROM recruitment_jobs
UNION ALL
SELECT 'news', COUNT(*) FROM news;
```

## 初始化数据

### 测试数据概览
- **用户**: 3个测试用户
- **养老机构**: 3个机构，包含特色和图片
- **家政公司**: 3个公司，包含服务和图片
- **快递包裹**: 4个包裹，包含跟踪记录
- **招聘职位**: 5个职位，包含要求和福利
- **新闻资讯**: 5条新闻，包含标签和点赞

### 数据特点
- 所有数据都是中文本地化的
- 包含完整的关联关系
- 提供丰富的测试场景

## 索引设计

### 主要索引
- 所有表都有主键索引
- 外键字段都有索引
- 常用查询字段有索引

### 特殊索引
- `news`表有全文索引（title, content）
- 地理位置字段有复合索引
- 唯一约束确保数据完整性

## 数据库用户

### 应用程序用户
- **用户名**: smartcity_app
- **密码**: smartcity_app_2024
- **权限**: SELECT, INSERT, UPDATE, DELETE

### 只读用户
- **用户名**: smartcity_readonly
- **密码**: smartcity_readonly_2024
- **权限**: SELECT

## Spring Boot配置

### 数据库连接配置
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smartcity?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: smartcity_app
    password: smartcity_app_2024
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
```

## 性能优化建议

1. **定期优化表**
   ```sql
   OPTIMIZE TABLE table_name;
   ```

2. **监控慢查询**
   ```sql
   SET GLOBAL slow_query_log = 'ON';
   SET GLOBAL long_query_time = 2;
   ```

3. **定期更新统计信息**
   ```sql
   ANALYZE TABLE table_name;
   ```

## 备份建议

### 定期备份
```bash
# 每日备份
mysqldump -u root -p smartcity > smartcity_backup_$(date +%Y%m%d).sql

# 压缩备份
mysqldump -u root -p smartcity | gzip > smartcity_backup_$(date +%Y%m%d).sql.gz
```

## 注意事项

1. **字符集**: 确保使用utf8mb4支持emoji
2. **时区**: 配置正确的时区设置
3. **权限**: 生产环境使用专用数据库用户
4. **备份**: 定期备份数据库
5. **监控**: 监控数据库性能和空间使用
