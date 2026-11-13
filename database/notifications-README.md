# 通知接入
执行 notifications.sql，设置环境变量 NOTIFICATIONS_CALLBACK_SECRET，使用 HTTPS。
POST /api/integrations/handling-result，请求头 X-Callback-Secret 为密钥。
JSON 字段：userId（平台用户 ID）、eventId（全局唯一事件 ID，重试保持一致）、businessId、title、content。第三方负责提供准确的业务与用户对应关系。相同 eventId 只生成一次通知。
用户接口 GET /api/notifications?page=0、GET /api/notifications/{id}、PUT /api/notifications/{id}/read，需要 Bearer token，每页 20 条。
