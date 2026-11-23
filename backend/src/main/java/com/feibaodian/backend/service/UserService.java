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

            // 2. 未提供令牌保留普通微信登录；提供令牌后必须验证成功
            String phone = wechatService.getPhoneNumber(request.getPhoneCode());

            // 3. 查找或创建用户
            Optional<User> existingUser = userRepository.findByOpenid(openid);
            Optional<User> phoneUser = phone == null ? Optional.empty() : userRepository.findByPhone(phone);
            if (phoneUser.isPresent() && (!existingUser.isPresent()
                    || !phoneUser.get().getId().equals(existingUser.get().getId()))) {
                // 仅首次微信登录可认领短信创建的账号，不自动合并已有微信账号。
                if (existingUser.isPresent() || !phoneUser.get().getOpenid().equals("phone_" + phone)) {
                    throw new IllegalStateException("该手机号已关联其他账号，请使用短信登录或联系客服");
                }
                existingUser = phoneUser;
                existingUser.get().setOpenid(openid);
                existingUser.get().setUnionid(authResult.getUnionid());
            }
            boolean isNewUser = !existingUser.isPresent();

            User user;
            if (isNewUser) {
                user = createNewUser(openid, authResult.getUnionid(), request.getUserInfo());
            } else {
                user = existingUser.get();
                updateUserInfo(user, request.getUserInfo());
            }

            requireActive(user);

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

        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.error("微信登录失败: {}", e.getMessage(), e);
            throw new IllegalStateException("微信登录暂不可用，请稍后重试");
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
        if (updateData.getPhone() != null && !java.util.Objects.equals(updateData.getPhone(), user.getPhone())) {
            throw new IllegalArgumentException("手机号不能通过资料接口修改，请通过手机号验证流程操作");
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
        throw new IllegalStateException("图形验证码不能验证手机归属，请使用短信验证码或微信手机号授权登录");
    }

    /**
     * 手机号登录
     */
    @Transactional
    public LoginResponse phoneLogin(PhoneLoginRequest request) {
        log.info("手机号登录请求");

        // 验证短信验证码
        if (!smsService.verifySmsCode(request.getPhone(), request.getCode())) {
            throw new RuntimeException("验证码错误或已过期");
        }

        // 查找或创建用户
        User user = userRepository.findByPhone(request.getPhone())
                .orElseGet(() -> createUserByPhone(request.getPhone()));

        requireActive(user);

        // 更新最后登录时间
        user.setLastLoginAt(LocalDateTime.now());
        user.setLoginCount(user.getLoginCount() + 1);
        user = userRepository.save(user);

        // 生成JWT token
        String token = jwtUtil.generateToken(user.getId(), user.getOpenid());

        log.info("手机号登录成功: userId={}", user.getId());

        return LoginResponse.builder()
                .token(token)
                .userInfo(LoginResponse.UserInfo.fromUser(user))
                .build();
    }

    /**
     * 根据手机号创建新用户
     */
    private void requireActive(User user) {
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new IllegalStateException("账号已停用");
        }
    }

    private User createUserByPhone(String phone) {
        log.info("创建手机号用户");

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
        user.setLoginCount(0);

        return userRepository.save(user);
    }
}
