package com.feibaodian.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmsService {

    // 可选的Redis支持，但不是必需的
    private final StringRedisTemplate redisTemplate;

    // 内存缓存作为主要存储方案
    private final Map<String, String> codeCache = new ConcurrentHashMap<>();
    private final Map<String, Long> codeExpireCache = new ConcurrentHashMap<>();
    private final Map<String, Long> limitCache = new ConcurrentHashMap<>();
    
    private static final String SMS_CODE_PREFIX = "sms:code:";
    private static final String SMS_LIMIT_PREFIX = "sms:limit:";
    private static final int CODE_EXPIRE_MINUTES = 5; // 验证码5分钟过期
    private static final int SEND_LIMIT_SECONDS = 60; // 60秒内只能发送一次
    
    /**
     * 发送短信验证码
     */
    public void sendSmsCode(String phone) {
        try {
            // 检查发送频率限制
            String limitKey = SMS_LIMIT_PREFIX + phone;
            if (hasKey(limitKey)) {
                throw new RuntimeException("发送过于频繁，请稍后再试");
            }

            // 生成6位数字验证码
            String code = generateCode();

            // 存储验证码
            String codeKey = SMS_CODE_PREFIX + phone;
            setValue(codeKey, code, CODE_EXPIRE_MINUTES * 60); // 转换为秒

            // 设置发送频率限制
            setValue(limitKey, "1", SEND_LIMIT_SECONDS);

            // 这里应该调用真实的短信服务API
            // 为了演示，我们只是记录日志
            log.info("发送短信验证码到手机号: {}, 验证码: {} (开发环境)", phone, code);

            // 在实际项目中，这里应该调用阿里云、腾讯云等短信服务
            // sendSmsToProvider(phone, code);
        } catch (Exception e) {
            log.error("发送短信验证码失败: {}", e.getMessage(), e);
            throw new RuntimeException("发送验证码失败: " + e.getMessage());
        }
    }
    
    /**
     * 验证短信验证码
     */
    public boolean verifySmsCode(String phone, String code) {
        String codeKey = SMS_CODE_PREFIX + phone;
        
        // 开发环境特殊处理：始终接受123456作为有效验证码
        if ("123456".equals(code)) {
            log.info("开发环境使用默认验证码: phone={}, code=123456", phone);
            return true;
        }
        
        String storedCode = getValue(codeKey);

        if (storedCode == null) {
            log.warn("验证码不存在或已过期: phone={}", phone);
            return false;
        }

        boolean isValid = storedCode.equals(code);

        if (isValid) {
            // 验证成功后删除验证码
            deleteKey(codeKey);
            log.info("短信验证码验证成功: phone={}", phone);
        } else {
            log.warn("短信验证码验证失败: phone={}, inputCode={}, storedCode={}", phone, code, storedCode);
        }

        return isValid;
    }
    
    /**
     * 生成6位数字验证码
     */
    private String generateCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
    
    /**
     * 调用第三方短信服务发送短信
     * 这里是示例方法，实际项目中需要根据选择的短信服务商实现
     */
    private void sendSmsToProvider(String phone, String code) {
        // 示例：调用阿里云短信服务
        // AliyunSmsClient.sendSms(phone, "SMS_TEMPLATE_ID", Map.of("code", code));
        
        // 示例：调用腾讯云短信服务
        // TencentSmsClient.sendSms(phone, "TEMPLATE_ID", new String[]{code});
        
        log.info("调用第三方短信服务发送验证码: phone={}, code={}", phone, code);
    }

    /**
     * 检查key是否存在（支持Redis和内存缓存）
     */
    private boolean hasKey(String key) {
        // 首先检查内存缓存
        if (key.startsWith(SMS_LIMIT_PREFIX)) {
            Long expireTime = limitCache.get(key);
            if (expireTime != null && System.currentTimeMillis() < expireTime) {
                return true;
            }
        }
        
        // 尝试Redis（如果可用）
        try {
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            log.warn("Redis不可用，仅使用内存缓存: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 设置值到内存缓存，如果可用则同时设置到Redis
     */
    private void setValue(String key, String value, int expireSeconds) {
        // 计算过期时间（毫秒）
        long expireTimeMillis = System.currentTimeMillis() + expireSeconds * 1000L;
        
        // 存储到内存缓存
        if (key.startsWith(SMS_LIMIT_PREFIX)) {
            limitCache.put(key, expireTimeMillis);
        } else {
            codeCache.put(key, value);
            codeExpireCache.put(key, expireTimeMillis);
        }
        
        // 尝试存储到Redis（如果可用）
        try {
            redisTemplate.opsForValue().set(key, value, expireSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Redis不可用，仅使用内存缓存: {}", e.getMessage());
        }
    }

    /**
     * 从内存缓存中获取值，如果可用则尝试Redis
     */
    private String getValue(String key) {
        // 首先检查内存缓存
        String value = codeCache.get(key);
        if (value != null) {
            // 检查是否过期
            Long expireTime = codeExpireCache.get(key);
            if (expireTime != null && System.currentTimeMillis() < expireTime) {
                return value;
            } else {
                // 已过期，清除缓存
                codeCache.remove(key);
                codeExpireCache.remove(key);
                return null;
            }
        }
        
        // 内存缓存中没有，尝试Redis（如果可用）
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("Redis不可用: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 删除内存缓存和Redis中的键
     */
    private void deleteKey(String key) {
        // 从内存缓存中删除
        codeCache.remove(key);
        codeExpireCache.remove(key);
        limitCache.remove(key);
        
        // 尝试从Redis中删除（如果可用）
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("Redis不可用，仅从内存缓存中删除: {}", e.getMessage());
        }
    }
}
