package com.feibaodian.backend.service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

/** 只操作 UUID 隔离的测试键，不发送短信，不清空数据库。 */
@EnabledIfEnvironmentVariable(named = "SMS_REDIS_TEST", matches = "true")
class SmsRedisIntegrationTest {
    LettuceConnectionFactory connection;
    StringRedisTemplate redis;
    String prefix;
    List<String> codeKeys;
    List<String> rateKeys;
    @BeforeEach void setup() {
        connection = new LettuceConnectionFactory(System.getenv().getOrDefault("SMS_REDIS_TEST_HOST", "localhost"),
            Integer.parseInt(System.getenv().getOrDefault("SMS_REDIS_TEST_PORT", "6379")));
        connection.afterPropertiesSet();
        redis = new StringRedisTemplate(connection); redis.afterPropertiesSet();
        prefix = "test:sms:{" + UUID.randomUUID() + "}:";
        codeKeys = List.of(prefix + "code", prefix + "attempts");
        rateKeys = List.of(prefix + "interval", prefix + "phone", prefix + "total");
    }
    @AfterEach void cleanup() {
        try { redis.delete(codeKeys); redis.delete(rateKeys); } finally { connection.destroy(); }
    }
    void store() { assertEquals(1L, redis.execute(SmsService.STORE, codeKeys, "hash")); }
    @Test void oneTimeAndExpiredCodes() throws Exception {
        store();
        assertTrue(redis.getExpire(codeKeys.get(0)) > 0 && redis.getExpire(codeKeys.get(0)) <= 300);
        assertEquals(1L, redis.execute(SmsService.VERIFY, codeKeys, "hash"));
        assertEquals(0L, redis.execute(SmsService.VERIFY, codeKeys, "hash"));
        store(); redis.expire(codeKeys.get(0), Duration.ofMillis(1)); Thread.sleep(20);
        assertEquals(0L, redis.execute(SmsService.VERIFY, codeKeys, "hash"));
    }
    @Test void fifthFailureInvalidatesCodeAndNewSendResetsAttempts() {
        store();
        for (int i=0; i<5; i++) assertEquals(0L, redis.execute(SmsService.VERIFY, codeKeys, "wrong"));
        assertEquals(0L, redis.execute(SmsService.VERIFY, codeKeys, "hash"));
        store(); assertEquals(1L, redis.execute(SmsService.VERIFY, codeKeys, "hash"));
    }
    @Test void cooldownAndDailyQuota() {
        assertEquals(1L, redis.execute(SmsService.RESERVE, rateKeys, "1", "10"));
        assertEquals(0L, redis.execute(SmsService.RESERVE, rateKeys, "1", "10"));
        redis.delete(rateKeys.get(0));
        assertEquals(-1L, redis.execute(SmsService.RESERVE, rateKeys, "1", "10"));
    }
    @Test void concurrentVerificationOnlyOneWinner() throws Exception {
        store();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            var jobs = new java.util.ArrayList<Callable<Long>>();
            for (int i=0; i<16; i++) jobs.add(() -> redis.execute(SmsService.VERIFY, codeKeys, "hash"));
            int successes = 0;
            for (Future<Long> result : pool.invokeAll(jobs)) successes += result.get();
            assertEquals(1, successes);
        } finally { pool.shutdownNow(); }
    }
}
