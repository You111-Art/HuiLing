package com.feibaodian.backend.service;

import com.feibaodian.backend.dto.CaptchaLoginRequest;
import com.feibaodian.backend.dto.LoginResponse;
import com.feibaodian.backend.dto.PhoneLoginRequest;
import com.feibaodian.backend.dto.WechatLoginRequest;
import com.feibaodian.backend.entity.User;
import com.feibaodian.backend.repository.UserRepository;
import com.feibaodian.backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final WechatService wechatService;
    private final JwtUtil jwtUtil;
    private final SmsService smsService;
    
    /**
     * 微信小程序登录
     */
    @Transactional
    public LoginResponse wechatLogin(WechatLoginRequest request) {
        try {
            // 1. 通过code获取微信用户信息
            WechatService.WechatAuthResult authResult = wechatService.getWechatUserInfo(request.getCode());
            String openid = authResult.getOpenid();

            // 2. 通过手机号动态令牌获取用户微信绑定手机号（可选，失败不阻断登录）
            String phone = wechatService.getPhoneNumber(request.getPhoneCode());

            // 3. 查找或创建用户
            Optional<User> existingUser = userRepository.findByOpenid(openid);
            boolean isNewUser = !existingUser.isPresent();

            User user;
            if (isNewUser) {
                user = createNewUser(openid, authResult.getUnionid(), request.getUserInfo());
            } else {
                user = existingUser.get();
                updateUserInfo(user, request.getUserInfo());
            }

            // 4. 保存手机号（微信一键授权获取）
            if (phone != null && !phone.isEmpty()) {
                user.setPhone(phone);
            }

            // 5. 更新登录信息
            user.setLastLoginAt(LocalDateTime.now());
            user.setLoginCount(user.getLoginCount() + 1);
            user = userRepository.save(user);

            // 6. 生成JWT token
            String token = jwtUtil.generateToken(user.getId(), user.getOpenid());

            // 7. 构建响应
            LoginResponse response = new LoginResponse();
            response.setToken(token);
            response.setUserInfo(LoginResponse.UserInfo.fromUser(user));
            response.setIsNewUser(isNewUser);

            log.info("用户登录成功: userId={}, openid={}, isNewUser={}, phone={}",
                user.getId(), openid, isNewUser, phone != null ? "已获取" : "未授权");

            return response;

        } catch (Exception e) {
            log.error("微信登录失败: {}", e.getMessage(), e);
            throw new RuntimeException("登录失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建新用户
     */
    private User createNewUser(String openid, String unionid, WechatLoginRequest.UserInfo userInfo) {
        User user = new User();
        user.setOpenid(openid);
        user.setUnionid(unionid);
        user.setStatus(1);
        user.setPoints(0);
        user.setLevel(1);
        user.setLoginCount(0);

        if (userInfo != null) {
            user.setNickname(userInfo.getNickName());
            user.setAvatar(userInfo.getAvatarUrl());
            user.setGender(userInfo.getGender());
            user.setCity(userInfo.getCity());
            user.setProvince(userInfo.getProvince());
            user.setCountry(userInfo.getCountry());
            user.setLanguage(userInfo.getLanguage());
        }

        log.info("创建新用户: openid={}, nickname={}", openid, user.getNickname());

        return user;
    }
    
    /**
     * 更新用户信息
     */
    private void updateUserInfo(User user, WechatLoginRequest.UserInfo userInfo) {
        if (userInfo != null) {
            if (userInfo.getNickName() != null) {
                user.setNickname(userInfo.getNickName());
            }
            if (userInfo.getAvatarUrl() != null) {
                user.setAvatar(userInfo.getAvatarUrl());
            }
            if (userInfo.getGender() != null) {
                user.setGender(userInfo.getGender());
            }
            if (userInfo.getCity() != null) {
                user.setCity(userInfo.getCity());
            }
            if (userInfo.getProvince() != null) {
                user.setProvince(userInfo.getProvince());
            }
            if (userInfo.getCountry() != null) {
                user.setCountry(userInfo.getCountry());
            }
            if (userInfo.getLanguage() != null) {
                user.setLanguage(userInfo.getLanguage());
            }
        }
    }
    
    /**
     * 根据ID获取用户信息
     */
    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }
    
    /**
     * 根据openid获取用户信息
     */
    public Optional<User> getUserByOpenid(String openid) {
        return userRepository.findByOpenid(openid);
    }
    
    /**
     * 更新用户资料
     */
    @Transactional
    public User updateUserProfile(Long userId, User updateData) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        // 更新允许修改的字段
        if (updateData.getNickname() != null) {
            user.setNickname(updateData.getNickname());
        }
        if (updateData.getAvatar() != null) {
            user.setAvatar(updateData.getAvatar());
        }
        if (updateData.getPhone() != null) {
            user.setPhone(updateData.getPhone());
        }
        if (updateData.getEmail() != null) {
            user.setEmail(updateData.getEmail());
        }
        if (updateData.getRealName() != null) {
            user.setRealName(updateData.getRealName());
        }
        if (updateData.getAddress() != null) {
            user.setAddress(updateData.getAddress());
        }
        
        return userRepository.save(user);
    }

    /**
     * 图形验证码登录
     */
    @Transactional
    public LoginResponse captchaLogin(CaptchaLoginRequest request) {
        log.info("图形验证码登录请求: phone={}", request.getPhone());

        // 图形验证码登录不需要验证码验证，因为前端已经验证过了
        // 这里可以添加额外的安全检查，比如频率限制等

        // 查找或创建用户
        User user = userRepository.findByPhone(request.getPhone())
                .orElseGet(() -> createUserByPhone(request.getPhone()));

        // 更新最后登录时间
        user.setLastLoginAt(LocalDateTime.now());
        user.setLoginCount(user.getLoginCount() + 1);
        user = userRepository.save(user);

        // 生成JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getOpenid());

        log.info("图形验证码登录成功: userId={}, phone={}, openid={}", user.getId(), user.getPhone(), user.getOpenid());

        return LoginResponse.builder()
                .token(token)
                .userInfo(LoginResponse.UserInfo.fromUser(user))
                .build();
    }

    /**
     * 手机号登录
     */
    @Transactional
    public LoginResponse phoneLogin(PhoneLoginRequest request) {
        log.info("手机号登录请求: phone={}", request.getPhone());

        // 验证短信验证码
        if (!smsService.verifySmsCode(request.getPhone(), request.getCode())) {
            throw new RuntimeException("验证码错误或已过期");
        }

        // 查找或创建用户
        User user = userRepository.findByPhone(request.getPhone())
                .orElseGet(() -> createUserByPhone(request.getPhone()));

        // 更新最后登录时间
        user.setLastLoginAt(LocalDateTime.now());
        user.setLoginCount(user.getLoginCount() + 1);
        user = userRepository.save(user);

        // 生成JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getOpenid());

        log.info("手机号登录成功: userId={}, phone={}, openid={}", user.getId(), user.getPhone(), user.getOpenid());

        return LoginResponse.builder()
                .token(token)
                .userInfo(LoginResponse.UserInfo.fromUser(user))
                .build();
    }

    /**
     * 根据手机号创建新用户
     */
    private User createUserByPhone(String phone) {
        log.info("创建新用户: phone={}", phone);

        User user = new User();
        user.setPhone(phone);
        // 为手机号登录用户生成唯一openid
        user.setOpenid("phone_" + phone);
        user.setNickname(phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2")); // 脱敏显示
        user.setAvatar("/images/default-avatar.png");
        user.setStatus(1);
        user.setPoints(0);
        user.setLevel(1);
        user.setLastLoginAt(LocalDateTime.now());
        user.setLoginCount(1);

        return userRepository.save(user);
    }
}
