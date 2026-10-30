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
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 通过code获取微信用户的openid和session_key
     */
    public WechatAuthResult getWechatUserInfo(String code) {
        // 开发环境模拟微信登录
        if (code.startsWith("test_")) {
            log.info("开发环境模拟微信登录: code={}", code);
            String openid = "mock_openid_" + code.substring(5);
            String sessionKey = "mock_session_key_" + System.currentTimeMillis();
            return new WechatAuthResult(openid, sessionKey, null);
        }

        try {
            String url = String.format(
                "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appId, appSecret, code
            );

            log.info("调用微信API获取用户信息: {}", url.replaceAll("secret=[^&]*", "secret=***"));

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            String responseBody = response.getBody();

            log.info("微信API响应: {}", responseBody);

            JsonNode jsonNode = objectMapper.readTree(responseBody);

            if (jsonNode.has("errcode")) {
                int errcode = jsonNode.get("errcode").asInt();
                String errmsg = jsonNode.get("errmsg").asText();
                log.error("微信API调用失败: errcode={}, errmsg={}", errcode, errmsg);
                throw new RuntimeException("微信登录失败: " + errmsg);
            }

            String openid = jsonNode.get("openid").asText();
            String sessionKey = jsonNode.get("session_key").asText();
            String unionid = jsonNode.has("unionid") ? jsonNode.get("unionid").asText() : null;

            return new WechatAuthResult(openid, sessionKey, unionid);

        } catch (Exception e) {
            log.error("调用微信API异常", e);
            throw new RuntimeException("微信登录失败: " + e.getMessage());
        }
    }
    
    /**
     * 通过手机号动态令牌code获取用户微信绑定的手机号
     * 小程序端 open-type="getPhoneNumber" 按钮回调返回的 code
     *
     * @param phoneCode 手机号动态令牌
     * @return 手机号，获取失败返回 null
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

            log.info("微信手机号API响应: {}", responseBody);

            JsonNode jsonNode = objectMapper.readTree(responseBody);

            if (jsonNode.has("errcode") && jsonNode.get("errcode").asInt() != 0) {
                int errcode = jsonNode.get("errcode").asInt();
                String errmsg = jsonNode.has("errmsg") ? jsonNode.get("errmsg").asText() : "";
                log.error("获取微信手机号失败: errcode={}, errmsg={}", errcode, errmsg);
                return null;
            }

            JsonNode phoneInfo = jsonNode.get("phone_info");
            if (phoneInfo != null && phoneInfo.has("phoneNumber")) {
                return phoneInfo.get("phoneNumber").asText();
            }
            return null;

        } catch (Exception e) {
            log.error("获取微信手机号异常: {}", e.getMessage(), e);
            // 手机号获取失败不阻断登录流程
            return null;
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
