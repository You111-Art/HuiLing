package com.feibaodian.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.List;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class SmsService {
    private final StringRedisTemplate redisTemplate;
    private final SmsSender sender;
    private final SecureRandom random = new SecureRandom();
    @Value("${sms.daily-phone-limit:10}") private int dailyPhoneLimit = 10;
    @Value("${sms.daily-total-limit:1000}") private int dailyTotalLimit = 1000;

    // 同一 hash tag 确保 Redis Cluster 的 Lua 多键操作落在同一 slot。
    static final String PREFIX = "sms:{login}:";
    static final DefaultRedisScript<Long> RESERVE = new DefaultRedisScript<>("""
        if redis.call('EXISTS', KEYS[1]) == 1 then return 0 end
        if tonumber(redis.call('GET', KEYS[2]) or '0') >= tonumber(ARGV[1]) then return -1 end
        if tonumber(redis.call('GET', KEYS[3]) or '0') >= tonumber(ARGV[2]) then return -1 end
        redis.call('SET', KEYS[1], '1', 'EX', 60)
        for i=2,3 do
          if redis.call('INCR', KEYS[i]) == 1 then redis.call('EXPIRE', KEYS[i], 86400) end
        end
        return 1
        """, Long.class);
    static final DefaultRedisScript<Long> VERIFY = new DefaultRedisScript<>("""
        local value = redis.call('GET', KEYS[1])
        if not value then return 0 end
        if value == ARGV[1] then
          redis.call('DEL', KEYS[1], KEYS[2])
          return 1
        end
        local attempts = redis.call('INCR', KEYS[2])
        if attempts == 1 then redis.call('EXPIRE', KEYS[2], 300) end
        if attempts >= 5 then redis.call('DEL', KEYS[1]) end
        return 0
        """, Long.class);
    static final DefaultRedisScript<Long> STORE = new DefaultRedisScript<>("""
        redis.call('SET', KEYS[1], ARGV[1], 'EX', 300)
        redis.call('DEL', KEYS[2])
        return 1
        """, Long.class);

    public void sendSmsCode(String phone) {
        validatePhone(phone);
        sender.checkConfigured();
        try {
            Long reserved = redisTemplate.execute(RESERVE,
                List.of(PREFIX + "interval:" + phone, PREFIX + "daily:" + phone, PREFIX + "daily:total"),
                String.valueOf(dailyPhoneLimit), String.valueOf(dailyTotalLimit));
            if (!Long.valueOf(1).equals(reserved)) {
                throw new IllegalStateException("发送过于频繁或已达今日限额，请稍后再试");
            }
            String code = String.format("%06d", random.nextInt(1000000));
            // 只有服务商受理成功才存验证码；失败保留限流，避免自动重试轰炸。
            sender.send(phone, code);
            Long stored = redisTemplate.execute(STORE, keys(phone), digest(phone, code));
            if (!Long.valueOf(1).equals(stored)) throw new IllegalStateException("验证码保存失败，请稍后重试");
        } catch (org.springframework.dao.DataAccessException e) {
            throw new IllegalStateException("验证码服务暂不可用，请稍后重试");
        }
    }

    public boolean verifySmsCode(String phone, String code) {
        validatePhone(phone);
        if (code == null || !code.matches("[0-9]{6}")) return false;
        try {
            return Long.valueOf(1).equals(redisTemplate.execute(VERIFY, keys(phone), digest(phone, code)));
        } catch (org.springframework.dao.DataAccessException e) {
            throw new IllegalStateException("验证码服务暂不可用，请稍后重试");
        }
    }

    private List<String> keys(String phone) {
        return List.of(PREFIX + "code:" + phone, PREFIX + "attempts:" + phone);
    }

    private void validatePhone(String phone) {
        if (phone == null || !phone.matches("1[3-9][0-9]{9}")) throw new IllegalArgumentException("手机号格式不正确");
    }

    private String digest(String phone, String code) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest((phone + ":" + code).getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException("验证码服务不可用");
        }
    }
}
