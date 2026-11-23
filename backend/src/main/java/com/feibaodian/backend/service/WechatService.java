package com.feibaodian.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class WechatService {
    
    @Value("${wechat.miniapp.app-id}")
    private String appId;
    
    @Value("${wechat.miniapp.app-secret}")
    private String appSecret;
    
    private final RestTemplate restTemplate = new org.springframework.boot.web.client.RestTemplateBuilder()
        .setConnectTimeout(java.time.Duration.ofSeconds(3))
        .setReadTimeout(java.time.Duration.ofSeconds(5)).build();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 通过code获取微信用户的openid和session_key
     */
    public WechatAuthResult getWechatUserInfo(String code) {
        if (appId == null || appId.isBlank() || appSecret == null || appSecret.isBlank()) {
            throw new IllegalStateException("微信登录配置缺失，请联系管理员配置 AppID 和 AppSecret");
        }
        try {
            String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appId, appSecret, code
            );

            log.info("调用微信登录接口");

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            String responseBody = response.getBody();



            JsonNode jsonNode = objectMapper.readTree(responseBody);

            if (jsonNode.path("errcode").asInt() != 0) {
                int errcode = jsonNode.get("errcode").asInt();
                log.error("微信登录接口失败: errcode={}", errcode);
                if (errcode == 41004 || errcode == 40013 || errcode == 40125) {
                    throw new IllegalStateException("微信登录配置无效，请联系管理员检查 AppID 和 AppSecret");
                }
                throw new IllegalStateException("微信登录失败（错误码 " + errcode + "），请重新授权登录");
            }

            String openid = jsonNode.get("openid").asText();
            String sessionKey = jsonNode.get("session_key").asText();
            String unionid = jsonNode.has("unionid") ? jsonNode.get("unionid").asText() : null;

            return new WechatAuthResult(openid, sessionKey, unionid);

        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            // 异常消息可能包含带有密钥的请求 URL，仅记录异常类型。
            log.error("微信登录接口请求或解析失败: {}", e.getClass().getSimpleName());
            throw new IllegalStateException("微信登录失败，请重试");
        }
    }
    
    /**
     * 通过手机号动态令牌code获取用户微信绑定的手机号
     * 小程序端 open-type="getPhoneNumber" 按钮回调返回的 code
     *
     * @param phoneCode 手机号动态令牌
     * @return 手机号；未提供令牌返回 null，授权失败抛出异常
     */
    public String getPhoneNumber(String phoneCode) {
        if (phoneCode == null || phoneCode.trim().isEmpty()) {
            return null;
        }

        try {
            String accessToken = getAccessToken();
            String url = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" + accessToken;

            log.info("调用微信API获取手机号");

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
            org.springframework.http.HttpEntity<String> entity =
                new org.springframework.http.HttpEntity<>(objectMapper.writeValueAsString(java.util.Collections.singletonMap("code", phoneCode)), headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            String responseBody = response.getBody();



            JsonNode jsonNode = objectMapper.readTree(responseBody);

            if (jsonNode.has("errcode") && jsonNode.get("errcode").asInt() != 0) {
                int errcode = jsonNode.get("errcode").asInt();
                String errmsg = jsonNode.has("errmsg") ? jsonNode.get("errmsg").asText() : "";
                log.error("获取微信手机号失败: errcode={}, errmsg={}", errcode, errmsg);
                throw new IllegalStateException("微信手机号授权失效，请重新授权");
            }

            JsonNode phoneInfo = jsonNode.get("phone_info");
            if (phoneInfo == null || !appId.equals(phoneInfo.path("watermark").path("appid").asText())
                    || !"86".equals(phoneInfo.path("countryCode").asText())) {
                throw new IllegalStateException("手机号授权信息无效或暂不支持该地区");
            }
            String phone = phoneInfo.path("purePhoneNumber").asText();
            if (!phone.matches("^1[3-9][0-9]{9}$")) {
                throw new IllegalStateException("手机号授权信息无效");
            }
            return phone;
        } catch (Exception e) {
            throw new IllegalStateException("微信手机号授权失败，请重新授权或使用短信登录");
        }
    }

    /**
     * 获取接口调用凭据 access_token
     */
    private String getAccessToken() {
        String url = String.format(
            "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s",
            appId, appSecret
        );

        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        JsonNode jsonNode;
        try {
            jsonNode = objectMapper.readTree(response.getBody());
        } catch (Exception e) {
            throw new RuntimeException("解析access_token响应失败");
        }

        if (jsonNode.has("errcode")) {
            int errcode = jsonNode.get("errcode").asInt();
            String errmsg = jsonNode.has("errmsg") ? jsonNode.get("errmsg").asText() : "";
            log.error("获取access_token失败: errcode={}, errmsg={}", errcode, errmsg);
            throw new RuntimeException("获取access_token失败: " + errmsg);
        }

        if (jsonNode.has("access_token")) {
            return jsonNode.get("access_token").asText();
        }
        throw new RuntimeException("获取access_token失败");
    }

    /**
     * 微信认证结果
     */
    public static class WechatAuthResult {
        private final String openid;
        private final String sessionKey;
        private final String unionid;
        
        public WechatAuthResult(String openid, String sessionKey, String unionid) {
            this.openid = openid;
            this.sessionKey = sessionKey;
            this.unionid = unionid;
        }
        
        public String getOpenid() {
            return openid;
        }
        
        public String getSessionKey() {
            return sessionKey;
        }
        
        public String getUnionid() {
            return unionid;
        }
    }
}
