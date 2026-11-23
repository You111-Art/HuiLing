package com.feibaodian.backend.service;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.RedisConnectionFailureException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class SmsServiceTest {
    StringRedisTemplate redis = mock(StringRedisTemplate.class);
    SmsSender sender = mock(SmsSender.class);
    SmsService service = new SmsService(redis, sender);
    String phone = "13800138000";

    @Test void noUniversalCode() {
        when(redis.execute(eq(SmsService.VERIFY), anyList(), anyString())).thenReturn(0L);
        assertFalse(service.verifySmsCode(phone, "123456"));
        verify(redis).execute(eq(SmsService.VERIFY), anyList(), anyString());
    }
    @Test void acceptedMessageIsStoredOnlyAfterProviderSuccess() {
        when(redis.execute(eq(SmsService.RESERVE), anyList(), anyString(), anyString())).thenReturn(1L);
        when(redis.execute(eq(SmsService.STORE), anyList(), anyString())).thenReturn(1L);
        service.sendSmsCode(phone);
        var order = inOrder(sender, redis);
        order.verify(sender).checkConfigured();
        order.verify(redis).execute(eq(SmsService.RESERVE), anyList(), anyString(), anyString());
        order.verify(sender).send(eq(phone), matches("[0-9]{6}"));
        order.verify(redis).execute(eq(SmsService.STORE), anyList(), matches("[a-f0-9]{64}"));
    }
    @Test void providerFailureDoesNotCreateValidCode() {
        when(redis.execute(eq(SmsService.RESERVE), anyList(), anyString(), anyString())).thenReturn(1L);
        doThrow(new IllegalStateException("provider rejected")).when(sender).send(anyString(), anyString());
        assertThrows(IllegalStateException.class, () -> service.sendSmsCode(phone));
        verify(redis, never()).execute(eq(SmsService.STORE), anyList(), anyString());
    }
    @Test void rateLimitedRequestNeverSends() {
        when(redis.execute(eq(SmsService.RESERVE), anyList(), anyString(), anyString())).thenReturn(0L);
        assertThrows(IllegalStateException.class, () -> service.sendSmsCode(phone));
        verify(sender, never()).send(anyString(), anyString());
    }
    @Test void unavailableRedisFailsClosed() {
        when(redis.execute(eq(SmsService.RESERVE), anyList(), anyString(), anyString()))
            .thenThrow(new RedisConnectionFailureException("offline"));
        assertThrows(IllegalStateException.class, () -> service.sendSmsCode(phone));
        verify(sender, never()).send(anyString(), anyString());
    }
    @Test void disabledProviderDoesNotConsumeQuota() {
        doThrow(new IllegalStateException("disabled")).when(sender).checkConfigured();
        assertThrows(IllegalStateException.class, () -> service.sendSmsCode(phone));
        verifyNoInteractions(redis);
    }
    @Test void invalidPhoneNeverReachesProvider() {
        assertThrows(IllegalArgumentException.class, () -> service.sendSmsCode("123"));
        verifyNoInteractions(redis, sender);
    }
}
