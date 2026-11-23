package com.feibaodian.backend.service;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
public class AliyunSmsSender implements SmsSender {
    @Value("${sms.enabled:false}") private boolean enabled;
    @Value("${sms.aliyun.access-key-id:}") private String accessKeyId;
    @Value("${sms.aliyun.access-key-secret:}") private String accessKeySecret;
    @Value("${sms.aliyun.sign-name:}") private String signName;
    @Value("${sms.aliyun.template-code:}") private String templateCode;

    public void checkConfigured() {
        if (!enabled || !StringUtils.hasText(accessKeyId) || !StringUtils.hasText(accessKeySecret)
                || !StringUtils.hasText(signName) || !StringUtils.hasText(templateCode)) {
            throw new IllegalStateException("短信登录暂未开通，请使用微信登录");
        }
    }

    public void send(String phone, String code) {
        checkConfigured();
        try {
            Client client = createClient();
            var response = client.sendSmsWithOptions(new SendSmsRequest().setPhoneNumbers(phone)
                .setSignName(signName).setTemplateCode(templateCode)
                .setTemplateParam("{\"code\":\"" + code + "\"}"), new RuntimeOptions().setAutoretry(false));
            if (response.getBody() == null || !"OK".equals(response.getBody().getCode())) {
                log.warn("短信服务拒绝请求: code={}", response.getBody() == null ? "EMPTY" : response.getBody().getCode());
                throw new IllegalStateException("短信发送失败，请稍后重试");
            }
        } catch (Exception e) {
            throw new IllegalStateException("短信发送失败，请稍后重试");
        }
    }

    Client createClient() throws Exception {
        return new Client(new Config().setAccessKeyId(accessKeyId)
            .setAccessKeySecret(accessKeySecret).setEndpoint("dysmsapi.aliyuncs.com")
            .setProtocol("https").setConnectTimeout(3000).setReadTimeout(5000));
    }
}
