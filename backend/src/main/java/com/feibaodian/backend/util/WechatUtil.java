package com.feibaodian.backend.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class WechatUtil {
    
    @Value("${wechat.miniapp.app-id}")
    private String appId;
    
    @Value("${wechat.miniapp.app-secret}")
    private String appSecret;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 通过code获取openid
     */
    public String getOpenidByCode(String code) {
        try {
            String url = "https://api.weixin.qq.com/sns/jscode2session";
            Map<String, String> params = new HashMap<>();
            params.put("appid", appId);
            params.put("secret", appSecret);
            params.put("js_code", code);
            params.put("grant_type", "authorization_code");
            
            // 构建请求URL
            StringBuilder urlBuilder = new StringBuilder(url);
            urlBuilder.append("?");
            params.forEach((key, value) -> urlBuilder.append(key).append("=").append(value).append("&"));
            
            String requestUrl = urlBuilder.toString();
            if (requestUrl.endsWith("&")) {
                requestUrl = requestUrl.substring(0, requestUrl.length() - 1);
            }
            
            log.info("请求微信API: {}", requestUrl);
            
            String response = restTemplate.getForObject(requestUrl, String.class);
            log.info("微信API响应: {}", response);
            
            JsonNode jsonNode = objectMapper.readTree(response);
            
            if (jsonNode.has("errcode")) {
                int errcode = jsonNode.get("errcode").asInt();
                if (errcode != 0) {
                    String errmsg = jsonNode.get("errmsg").asText();
                    log.error("微信API错误: errcode={}, errmsg={}", errcode, errmsg);
                    throw new RuntimeException("微信API错误: " + errmsg);
                }
            }
            
            if (jsonNode.has("openid")) {
                return jsonNode.get("openid").asText();
            } else {
                log.error("微信API响应中没有openid字段");
                throw new RuntimeException("获取openid失败");
            }
            
        } catch (Exception e) {
            log.error("获取openid失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取openid失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取微信访问令牌
     */
    public String getAccessToken() {
        try {
            String url = "https://api.weixin.qq.com/cgi-bin/token";
            Map<String, String> params = new HashMap<>();
            params.put("grant_type", "client_credential");
            params.put("appid", appId);
            params.put("secret", appSecret);
            
            // 构建请求URL
            StringBuilder urlBuilder = new StringBuilder(url);
            urlBuilder.append("?");
            params.forEach((key, value) -> urlBuilder.append(key).append("=").append(value).append("&"));
            
            String requestUrl = urlBuilder.toString();
            if (requestUrl.endsWith("&")) {
                requestUrl = requestUrl.substring(0, requestUrl.length() - 1);
            }
            
            String response = restTemplate.getForObject(requestUrl, String.class);
            JsonNode jsonNode = objectMapper.readTree(response);
            
            if (jsonNode.has("errcode")) {
                int errcode = jsonNode.get("errcode").asInt();
                if (errcode != 0) {
                    String errmsg = jsonNode.get("errmsg").asText();
                    log.error("获取access_token失败: errcode={}, errmsg={}", errcode, errmsg);
                    throw new RuntimeException("获取access_token失败: " + errmsg);
                }
            }
            
            if (jsonNode.has("access_token")) {
                return jsonNode.get("access_token").asText();
            } else {
                throw new RuntimeException("获取access_token失败");
            }
            
        } catch (Exception e) {
            log.error("获取access_token失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取access_token失败: " + e.getMessage());
        }
    }
    
    /**
     * 发送模板消息
     */
    public boolean sendTemplateMessage(String openid, String templateId, Map<String, Object> data) {
        try {
            String accessToken = getAccessToken();
            String url = "https://api.weixin.qq.com/cgi-bin/message/wxopen/template/send?access_token=" + accessToken;
            
            Map<String, Object> message = new HashMap<>();
            message.put("touser", openid);
            message.put("template_id", templateId);
            message.put("data", data);
            
            String response = restTemplate.postForObject(url, message, String.class);
            JsonNode jsonNode = objectMapper.readTree(response);
            
            int errcode = jsonNode.get("errcode").asInt();
            if (errcode == 0) {
                log.info("模板消息发送成功");
                return true;
            } else {
                String errmsg = jsonNode.get("errmsg").asText();
                log.error("模板消息发送失败: errcode={}, errmsg={}", errcode, errmsg);
                return false;
            }
            
        } catch (Exception e) {
            log.error("发送模板消息失败: {}", e.getMessage(), e);
            return false;
        }
    }
}
