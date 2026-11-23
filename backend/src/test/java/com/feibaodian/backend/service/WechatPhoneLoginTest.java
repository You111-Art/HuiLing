package com.feibaodian.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.MediaType;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;

class WechatPhoneLoginTest {
    WechatService service;
    MockRestServiceServer server;
    @BeforeEach void setup() {
        service = new WechatService();
        ReflectionTestUtils.setField(service, "appId", "wx-test");
        ReflectionTestUtils.setField(service, "appSecret", "fake-secret");
        server = MockRestServiceServer.bindTo((RestTemplate) ReflectionTestUtils.getField(service, "restTemplate")).build();
    }
    void token() {
        server.expect(requestTo(containsString("/cgi-bin/token")))
            .andRespond(withSuccess("{\"access_token\":\"fake-token\"}", MediaType.APPLICATION_JSON));
    }
    @Test void missingSecretFailsBeforeCallingWechat() {
        ReflectionTestUtils.setField(service, "appSecret", " ");
        IllegalStateException error = assertThrows(IllegalStateException.class,
            () -> service.getWechatUserInfo("login-code"));
        assertTrue(error.getMessage().contains("AppSecret"));
        server.verify();
    }
    @Test void wechatConfigurationErrorRemainsActionable() {
        server.expect(requestTo(containsString("/jscode2session")))
            .andRespond(withSuccess("{\"errcode\":41004,\"errmsg\":\"appsecret missing\"}", MediaType.APPLICATION_JSON));
        IllegalStateException error = assertThrows(IllegalStateException.class,
            () -> service.getWechatUserInfo("login-code"));
        assertTrue(error.getMessage().contains("AppSecret"));
        assertFalse(error.getMessage().contains("fake-secret"));
        server.verify();
    }
    @Test void successfulLoginAcceptsZeroErrorCode() {
        server.expect(requestTo(containsString("/jscode2session")))
            .andRespond(withSuccess("{\"errcode\":0,\"openid\":\"test-user\",\"session_key\":\"test-session\"}", MediaType.APPLICATION_JSON));
        assertEquals("test-user", service.getWechatUserInfo("login-code").getOpenid());
        server.verify();
    }
    @Test void verifiedPhoneReturned() {
        token();
        server.expect(requestTo(containsString("/getuserphonenumber")))
            .andExpect(content().json("{\"code\":\"phone-code\"}"))
            .andRespond(withSuccess("""
                {"errcode":0,"phone_info":{"purePhoneNumber":"13800138000","countryCode":"86","watermark":{"appid":"wx-test"}}}
                """, MediaType.APPLICATION_JSON));
        assertEquals("13800138000", service.getPhoneNumber("phone-code"));
        server.verify();
    }
    @Test void expiredPhoneCodeMustNotSilentlyLogin() {
        token();
        server.expect(requestTo(containsString("/getuserphonenumber")))
            .andRespond(withSuccess("{\"errcode\":40029,\"errmsg\":\"invalid code\"}", MediaType.APPLICATION_JSON));
        assertThrows(IllegalStateException.class, () -> service.getPhoneNumber("expired"));
        server.verify();
    }
    @Test void mismatchedAppRejected() {
        token();
        server.expect(requestTo(containsString("/getuserphonenumber")))
            .andRespond(withSuccess("""
                {"errcode":0,"phone_info":{"purePhoneNumber":"13800138000","countryCode":"86","watermark":{"appid":"other-app"}}}
                """, MediaType.APPLICATION_JSON));
        assertThrows(IllegalStateException.class, () -> service.getPhoneNumber("code"));
    }
    @Test void ordinaryWechatLoginDoesNotRequirePhone() {
        assertNull(service.getPhoneNumber(null));
        server.verify();
    }
    @Test void testPrefixIsNotAnAuthenticationBypass() {
        server.expect(requestTo(containsString("/jscode2session")))
            .andRespond(withSuccess("{\"errcode\":40029,\"errmsg\":\"invalid\"}", MediaType.APPLICATION_JSON));
        assertThrows(IllegalStateException.class, () -> service.getWechatUserInfo("test_victim"));
        server.verify();
    }
}
