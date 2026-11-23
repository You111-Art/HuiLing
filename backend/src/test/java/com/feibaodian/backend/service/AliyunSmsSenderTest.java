package com.feibaodian.backend.service;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.*;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class AliyunSmsSenderTest {
    Client client = mock(Client.class);
    AliyunSmsSender sender = new AliyunSmsSender() {
        @Override Client createClient() { return client; }
    };
    void configure() {
        ReflectionTestUtils.setField(sender, "enabled", true);
        for (String field : new String[]{"accessKeyId", "accessKeySecret", "signName", "templateCode"}) {
            ReflectionTestUtils.setField(sender, field, "test-only");
        }
    }
    @Test void unconfiguredProviderCannotPretendToSend() {
        assertThrows(IllegalStateException.class, () -> sender.send("13800138000", "654321"));
        verifyNoInteractions(client);
    }
    @Test void providerSuccess() throws Exception {
        configure();
        when(client.sendSmsWithOptions(any(), any())).thenReturn(new SendSmsResponse()
            .setBody(new SendSmsResponseBody().setCode("OK")));
        sender.send("13800138000", "654321");
        verify(client).sendSmsWithOptions(argThat(r -> r.getPhoneNumbers().equals("13800138000")
            && r.getTemplateParam().equals("{\"code\":\"654321\"}")), argThat(r -> !r.getAutoretry()));
    }
    @Test void providerRejectionIsFailure() throws Exception {
        configure();
        when(client.sendSmsWithOptions(any(), any())).thenReturn(new SendSmsResponse()
            .setBody(new SendSmsResponseBody().setCode("isv.BUSINESS_LIMIT_CONTROL")));
        assertThrows(IllegalStateException.class, () -> sender.send("13800138000", "654321"));
    }
    @Test void timeoutDoesNotExposeProviderDetails() throws Exception {
        configure();
        when(client.sendSmsWithOptions(any(), any())).thenThrow(new RuntimeException("secret details"));
        var error = assertThrows(IllegalStateException.class, () -> sender.send("13800138000", "654321"));
        assertFalse(error.getMessage().contains("secret"));
    }
}
