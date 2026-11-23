package com.feibaodian.backend.service;

import com.feibaodian.backend.dto.*;
import com.feibaodian.backend.entity.User;
import com.feibaodian.backend.repository.UserRepository;
import com.feibaodian.backend.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class PhoneLoginTest {
    UserRepository users = mock(UserRepository.class);
    WechatService wechat = mock(WechatService.class);
    SmsService sms = mock(SmsService.class);
    JwtUtil jwt = mock(JwtUtil.class);
    UserService service = new UserService(users, wechat, jwt, sms);
    User user;
    @BeforeEach void setup() {
        user = new User(); user.setId(1L); user.setPhone("13800138000"); user.setOpenid("phone_13800138000");
        when(users.findByPhone(user.getPhone())).thenReturn(Optional.of(user));
        when(users.save(any())).thenAnswer(i -> i.getArgument(0));
        when(jwt.generateToken(anyLong(), anyString())).thenReturn("signed-token");
    }
    PhoneLoginRequest request() {
        PhoneLoginRequest r = new PhoneLoginRequest(); r.setPhone(user.getPhone()); r.setCode("654321"); return r;
    }
    @Test void invalidSmsNeverIssuesToken() {
        assertThrows(RuntimeException.class, () -> service.phoneLogin(request()));
        verifyNoInteractions(jwt);
        verify(users, never()).save(any());
    }
    @Test void verifiedSmsLogsIntoExistingAccount() {
        when(sms.verifySmsCode(user.getPhone(), "654321")).thenReturn(true);
        assertEquals("signed-token", service.phoneLogin(request()).getToken());
        assertEquals(1, user.getLoginCount());
    }
    @Test void disabledAccountRejected() {
        user.setStatus(0);
        when(sms.verifySmsCode(user.getPhone(), "654321")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.phoneLogin(request()));
        verifyNoInteractions(jwt);
    }
    @Test void captchaCannotReplacePhoneVerification() {
        assertThrows(IllegalStateException.class, () -> service.captchaLogin(new CaptchaLoginRequest()));
        verifyNoInteractions(jwt);
    }
    @Test void profileCannotOverwriteLoginPhone() {
        when(users.findById(1L)).thenReturn(Optional.of(user));
        User update = new User(); update.setPhone("13900139000");
        assertThrows(IllegalArgumentException.class, () -> service.updateUserProfile(1L, update));
        verify(users, never()).save(any());
    }
    @Test void wechatCanClaimSmsAccountWithVerifiedPhone() {
        when(wechat.getWechatUserInfo("wx-code")).thenReturn(new WechatService.WechatAuthResult("real-openid", "key", null));
        when(wechat.getPhoneNumber("phone-code")).thenReturn(user.getPhone());
        when(users.findByOpenid("real-openid")).thenReturn(Optional.empty());
        WechatLoginRequest r = new WechatLoginRequest(); r.setCode("wx-code"); r.setPhoneCode("phone-code");
        assertEquals("signed-token", service.wechatLogin(r).getToken());
        assertEquals("real-openid", user.getOpenid());
    }
    @Test void conflictingWechatAccountIsNotOverwritten() {
        user.setOpenid("another-openid");
        when(wechat.getWechatUserInfo("wx-code")).thenReturn(new WechatService.WechatAuthResult("real-openid", "key", null));
        when(wechat.getPhoneNumber("phone-code")).thenReturn(user.getPhone());
        when(users.findByOpenid("real-openid")).thenReturn(Optional.empty());
        WechatLoginRequest r = new WechatLoginRequest(); r.setCode("wx-code"); r.setPhoneCode("phone-code");
        assertThrows(RuntimeException.class, () -> service.wechatLogin(r));
        assertEquals("another-openid", user.getOpenid());
        verifyNoInteractions(jwt);
    }
}
