package com.feibaodian.backend.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class WechatLoginRequest {
    
    @NotBlank(message = "微信授权码不能为空")
    private String code;
    
    private UserInfo userInfo;

    /**
     * 微信手机号动态令牌
     * 小程序端 open-type="getPhoneNumber" 按钮回调返回的 code，
     * 后端可调用微信 getuserphonenumber 接口换取真实手机号（可选）
     */
    private String phoneCode;

    @Data
    public static class UserInfo {
        private String nickName;
        private String avatarUrl;
        private Integer gender;
        private String city;
        private String province;
        private String country;
        private String language;
    }
}
