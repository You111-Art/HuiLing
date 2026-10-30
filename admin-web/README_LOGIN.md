# 🚀 快速登录指南

## 📋 前置条件

- ✅ MySQL 数据库已创建（smartcity）
- ✅ Node.js 已安装（v16+）
- ✅ Maven 已安装

## 🎯 三步登录

### 第一步：创建管理员账号

在项目根目录执行：

```bash
mysql -u root -p smartcity < database/add_admin_user.sql
```

**或者**在 MySQL 客户端中执行：

```sql
USE smartcity;

INSERT INTO users (openid, phone, nickname, real_name, level, status, created_at, updated_at)
VALUES ('admin_13800138000', '13800138000', '系统管理员', '管理员', 10, 1, NOW(), NOW())
ON DUPLICATE KEY UPDATE level = 10, status = 1;
```

### 第二步：启动服务

**启动后端**（新终端窗口）：
```bash
cd backend
mvn spring-boot:run
```

等待看到：`Started FeibaodianApplication in X seconds`

**启动前端**（新终端窗口）：
```bash
cd admin-web
npm install    # 首次运行
npm run dev
```

或者直接双击 `admin-web/快速测试.bat`

### 第三步：登录

1. 浏览器访问：http://localhost:5173
2. 选择 **"手机号登录"** 标签
3. 输入信息：
   ```
   手机号：13800138000
   验证码：123456
   ```
4. 点击 **"登录"** 按钮

## 🎉 成功！

登录成功后会自动跳转到仪表盘页面。

---

## 🔧 故障排查

### ❌ 问题：提示"当前账号无管理员权限"

**原因**：前端白名单配置限制

**解决**：编辑 `admin-web/.env.development`，确保包含你的手机号：
```env
VITE_ADMIN_PHONES=13800138000,13900139000
```

或者设为空以关闭白名单：
```env
VITE_ADMIN_PHONES=
```

重启前端服务。

---

### ❌ 问题：提示"验证码不存在或已过期"

**原因**：后端未启动或验证码错误

**解决**：
1. 确认后端正在运行（访问 http://localhost:8086/api 应该返回 404 而不是连接失败）
2. 使用固定验证码 `123456`
3. 如果使用短信验证码，查看后端控制台日志获取真实验证码

---

### ❌ 问题：前端无法访问

**原因**：端口被占用或依赖未安装

**解决**：
```bash
cd admin-web
npm install
npm run dev
```

检查是否有其他程序占用 5173 端口。

---

### ❌ 问题：后端启动失败

**原因**：数据库连接失败或端口被占用

**解决**：
1. 检查 MySQL 是否运行
2. 检查 `backend/src/main/resources/application.yml` 中的数据库配置
3. 确认 8086 端口未被占用

---

## 📱 测试账号

| 手机号 | 验证码 | 角色 | 说明 |
|--------|--------|------|------|
| 13800138000 | 123456 | 系统管理员 | 主管理员账号 |
| 13900139000 | 123456 | 测试管理员 | 测试用账号 |
| 任意手机号 | 123456 | 普通用户 | 需手动提升为管理员 |

## 🔐 提升普通用户为管理员

如果通过注册页面创建了新账号，需要在数据库中提升权限：

```sql
USE smartcity;

-- 查看用户
SELECT id, phone, nickname, level FROM users WHERE phone = '你的手机号';

-- 提升为管理员（level=10）
UPDATE users SET level = 10 WHERE phone = '你的手机号';

-- 验证
SELECT id, phone, nickname, level FROM users WHERE phone = '你的手机号';
```

## 📖 更多信息

- 详细测试指南：`admin-web/测试登录指南.md`
- 更新日志：`admin-web/CHANGELOG.md`
- 项目文档：`.kiro/specs/admin-management-system/`

## 🎨 界面预览

登录页面包含：
- 🔵 手机号登录（使用固定验证码 123456）
- 📱 短信验证码登录（查看后端日志获取验证码）
- 📝 注册入口（点击"没有账号？点击注册"）

登录成功后可以看到：
- 📊 仪表盘（统计数据和待处理事项）
- 👥 用户管理
- 🏥 养老服务管理
- 👶 儿童援助管理
- 💬 用户反馈管理
- 🏢 场馆预订管理
- 🛡️ 保险服务管理
- 💼 招聘求职管理
- 📰 新闻资讯管理
- 🎪 首页轮播图管理

## ⚡ 一键启动（Windows）

双击 `admin-web/快速测试.bat` 即可自动：
1. 检查环境
2. 安装依赖
3. 启动开发服务器
4. 打开浏览器

---

**祝测试顺利！** 🎉

如有问题，请查看 `admin-web/测试登录指南.md` 中的常见问题解答。
