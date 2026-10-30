# 智慧城市后台管理系统（Admin Web）

基于 **Vue 3 + Ant Design Vue 4 + TypeScript** 的单页管理后台，对接 Spring Boot 后端（`http://localhost:8086/api`）。

---

## 目录

- [技术栈](#技术栈)
- [快速启动](#快速启动)
- [构建与部署](#构建与部署)
- [环境变量](#环境变量)
- [目录结构](#目录结构)
- [API 对接说明](#api-对接说明)
- [测试](#测试)
- [常见问题](#常见问题)

---

## 技术栈

| 层次 | 选型 |
|------|------|
| 框架 | Vue 3.4（Composition API + `<script setup>`） |
| 构建 | Vite 5 |
| 语言 | TypeScript 5 |
| UI | Ant Design Vue 4.x |
| 路由 | Vue Router 4 |
| 状态 | Pinia 2 |
| HTTP | Axios 1.x |
| 图表 | ECharts 5 |
| 测试 | Vitest 2 |

---

## 快速启动

### 前置条件

- Node.js ≥ 18
- 后端服务已启动（`http://localhost:8086`）

### 安装依赖

```bash
cd admin-web
npm install
```

### 开发模式

```bash
npm run dev
```

浏览器访问 `http://localhost:5173`

### 默认登录账号

使用手机号 + 图形验证码登录（对接 `/api/auth/captcha/login`）。

测试账号见 `database/add_admin_user.sql`，或联系后端同学获取。

---

## 构建与部署

### 生产构建

```bash
npm run build
```

产物输出到 `admin-web/dist/`。

### Nginx 配置示例

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端静态资源
    root /path/to/admin-web/dist;
    index index.html;

    # SPA 路由支持
    location / {
        try_files $uri $uri/ /index.html;
    }

    # 反向代理后端 API
    location /api/ {
        proxy_pass http://localhost:8086/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

> 生产环境请配置 HTTPS 证书（Let's Encrypt 或商业证书）。

---

## 环境变量

| 变量 | 说明 | 默认值 |
|------|------|--------|
| `VITE_API_BASE` | 后端 API 基础地址 | `http://localhost:8086/api` |
| `VITE_APP_TITLE` | 页面标题 | `智慧城市后台管理` |
| `VITE_ADMIN_PHONES` | 允许登录的手机号白名单（逗号分隔） | `13800138000` |
| `VITE_PROXY_API` | 开发时是否启用 Vite 代理（`true`/`false`） | `false` |

`.env.development` 用于本地开发，`.env.production` 用于生产构建，均已提交到仓库（不含敏感信息）。

---

## 目录结构

```
src/
├── api/              # 所有 API 调用（禁止在组件内直接拼 URL）
│   ├── request.ts    # Axios 实例 + 拦截器
│   ├── auth.ts
│   ├── feedback.ts
│   └── ...
├── components/       # 通用组件
│   ├── StatusTag.vue     # 枚举状态标签
│   ├── TableToolbar.vue  # 列表工具栏
│   ├── PageContainer.vue # 页面容器
│   └── ImageUploader.vue # 图片上传
├── layouts/
│   └── BasicLayout.vue   # 主布局（顶栏 + 侧边栏）
├── router/
│   └── index.ts          # 路由配置 + 守卫
├── store/
│   ├── user.ts           # 登录态
│   └── app.ts            # 侧边栏折叠等
├── utils/
│   ├── enum.ts           # 业务枚举映射
│   ├── format.ts         # 日期/图片 URL 格式化
│   └── storage.ts        # localStorage 封装
├── views/                # 页面组件（按模块分目录）
└── styles/
    └── global.less
```

---

## API 对接说明

### 认证

所有请求自动携带 `Authorization: Bearer <token>`（由 `request.ts` 拦截器注入）。

### 特殊请求头

| 接口前缀 | 额外请求头 | 说明 |
|----------|-----------|------|
| `/children-assistance/admin/` | `Admin-Name` | 当前管理员姓名 |
| `/feedback/` | `Admin-Id` | 当前管理员 ID |
| 所有接口 | `User-Id` | 当前用户 ID |

### 响应格式

后端统一返回 `ApiResponse<T>`：

```json
{
  "success": true,
  "data": { ... },
  "message": "操作成功",
  "error": null
}
```

拦截器自动解包，调用方直接得到 `data` 字段的值。失败时自动弹出 `message.error`。

### 待后端补充的接口

以下接口前端已预留占位，后端补充后前端无需改动页面逻辑，只需取消注释或替换 API 调用：

| 模块 | 待补接口 |
|------|---------|
| 首页轮播图 | `POST/PUT/DELETE /admin/home/banners` |
| 新闻 | `POST/PUT/DELETE /admin/news` |
| 乡镇文化 | `POST/PUT/DELETE /admin/town-culture/**` |
| 家政服务 | `POST/PUT/DELETE /admin/housekeeping/**` |
| 快递 | `POST/PUT /admin/express/tracks` |
| 反诈骗 | `POST/PUT/DELETE /admin/anti-fraud/**` |
| 图片上传 | `POST /admin/upload/image` |
| 图片列表 | `GET /admin/images/list` |
| 用户列表 | `GET /admin/users`、`PUT /admin/users/{id}/status` |
| 求职申请状态 | `PUT /recruitment/applications/{id}/status` |

---

## 测试

```bash
# 单次运行（CI 推荐）
npm run test

# 监听模式（开发时）
npm run test:watch

# 覆盖率报告
npm run test:coverage
```

测试文件位于 `src/utils/__tests__/`，覆盖 `format.ts` 和 `request.ts` 的核心逻辑。

---

## 常见问题

**Q: 登录后跳转到 `/dashboard` 但页面空白？**

检查后端是否正常运行，以及 `.env.development` 中 `VITE_API_BASE` 是否正确。

**Q: 图片不显示？**

确认后端 `./images/` 目录存在且有读取权限，或检查 `VITE_API_BASE` 配置。

**Q: 开发时跨域报错？**

将 `.env.development` 中 `VITE_PROXY_API` 设为 `true`，Vite 会自动代理 `/api` 请求。

**Q: 如何新增一个业务模块？**

1. 在 `src/api/` 新建 `xxx.ts`，封装接口
2. 在 `src/views/xxx/` 新建页面组件
3. 在 `src/router/index.ts` 的 `adminMenuRoutes` 中注册路由
4. 如有新枚举，在 `src/utils/enum.ts` 补充映射
