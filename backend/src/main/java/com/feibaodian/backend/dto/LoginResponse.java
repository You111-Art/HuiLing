package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    
    private String token;
    private UserInfo userInfo;
    private Boolean isNewUser;
    
    @Data
    public static class UserInfo {
        private Long id;
        private String openid;
        private String nickname;
        private String avatar;
        private Integer gender;
        private String phone;
        private String email;
        private String realName;
        private String address;
        private String city;
        private String province;
        private String country;
        private String language;
        private Integer status;
        private Integer points;
        private Integer level;
        private LocalDateTime lastLoginAt;
        private Integer loginCount;
        private LocalDateTime createdAt;
        
        public static UserInfo fromUser(User user) {
            UserInfo userInfo = new UserInfo();
            userInfo.setId(user.getId());
            userInfo.setOpenid(user.getOpenid());
            userInfo.setNickname(user.getNickname());
            userInfo.setAvatar(user.getAvatar());
            userInfo.setGender(user.getGender());
            userInfo.setPhone(user.getPhone());
            userInfo.setEmail(user.getEmail());
            userInfo.setRealName(user.getRealName());
            userInfo.setAddress(user.getAddress());
            userInfo.setCity(user.getCity());
            userInfo.setProvince(user.getProvince());
            userInfo.setCountry(user.getCountry());
            userInfo.setLanguage(user.getLanguage());
            userInfo.setStatus(user.getStatus());
            userInfo.setPoints(user.getPoints());
            userInfo.setLevel(user.getLevel());
            userInfo.setLastLoginAt(user.getLastLoginAt());
            userInfo.setLoginCount(user.getLoginCount());
            userInfo.setCreatedAt(user.getCreatedAt());
            return userInfo;
        }
    }
}
