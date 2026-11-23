# 意见反馈截图

小程序保留选图临时路径用于预览，在提交反馈前通过 `POST /api/feedback/images` 上传每张截图。接口使用现有 JWT 校验，接收 multipart 的 `file` 字段，返回 `relativePath` 和 `url`。小程序用当前 API 基础地址拼接 `relativePath`，将完整 HTTP(S) 地址提交到 `POST /api/feedback`，由现有 `feedback_images.image_url` 字段保存，无需数据库迁移。

截图保存在 `app.upload.image-dir/feedback/yyyy-MM/`，通过已有 `/api/images/**` 映射读取。最多三张，单张不超过 5MB，支持 jpg、png、webp。提交接口会拒绝临时路径、未上传的文件地址以及超过三张的截图。

任何截图上传失败都会中止提交并保留表单；再次提交时复用本次页面中已上传的截图。后台反馈详情提供缩略图及点击放大预览。本地保存仅表示尚未提交的本机记录，不宣称会自动同步。

## 发布与验收

- 先发布后端上传接口，再发布小程序和管理端。保留配置的图片存储目录；多实例部署时需共用该目录。
- 在正式小程序中确认 API 域名已配置为上传合法域名，并检查上传返回的 `/api/images/feedback/...` 地址能从客服浏览器访问。
- 真机选择 1～3 张截图后提交，在后台打开该反馈并放大预览；断网上传失败后，确认没有生成反馈，恢复网络后重试。
- 历史记录中的本机临时路径不含图片内容，无法从服务端恢复，需用户重新上传。

## 自动验证

```powershell
node --test miniprogram/tests/feedback.test.cjs
```

后端使用 JDK 17，在 `backend` 下执行：

```powershell
mvn -o -Dtest=FeedbackImageControllerTest test
```

测试覆盖认证、存储及无需登录读取图片、上传失败中止提交、重试复用、无截图提交、临时路径拦截、格式/大小/数量限制。

管理端在 `admin-web` 下执行 `npm.cmd run build`，验证类型与生产构建。

## 2026-11-19 本地运行验收

出现“上传失败 (500)”时，本机 8094 后端仍是添加上传接口前启动的进程。日志显示 `POST /api/feedback/images` 抛出 `HttpRequestMethodNotSupportedException`，被通用异常处理转成了 500。

已使用 JDK 17 重新打包，并将本地 8094 服务重启为 `backend/target/smartcity-backend-1.0.0.jar`，工作目录仍为 `backend`。运行日志为 `backend/logs/feedback-runtime.out.log` 和 `feedback-runtime.err.log`。此操作只更新本地开发服务。

实际通过本地 HTTP 接口验证了：带登录令牌上传 PNG、无令牌读取图片、保存反馈、重新查询反馈取得图片地址。验证记录和图片已清理。小程序 12 项测试、后端 11 项测试通过。接口方法不匹配现在返回 405；小程序会明确提示更新并重启后端，其他上传错误保留服务器返回的原因。

当前服务在后台运行；后续若改用 IDE 启动，先停止占用 8094 端口的本项目 Java 进程。
