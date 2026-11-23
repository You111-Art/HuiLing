package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.dto.CaptchaLoginRequest;
import com.feibaodian.backend.dto.LoginResponse;
import com.feibaodian.backend.dto.PhoneLoginRequest;
import com.feibaodian.backend.dto.SendSmsRequest;
import com.feibaodian.backend.dto.WechatLoginRequest;
import com.feibaodian.backend.entity.User;
import com.feibaodian.backend.service.SmsService;
import com.feibaodian.backend.service.UserService;
import com.feibaodian.backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final UserService userService;
    private final SmsService smsService;
    private final JwtUtil jwtUtil;
    
    /**
     * 微信小程序登录
     */
    @PostMapping("/wechat/login")
    public ApiResponse<LoginResponse> wechatLogin(@Valid @RequestBody WechatLoginRequest request) {
        try {
            log.info("微信小程序登录请求");
            LoginResponse result = userService.wechatLogin(request);
            return ApiResponse.success("登录成功", result);
        } catch (IllegalStateException e) {
            return ApiResponse.error(e.getMessage());
        } catch (Exception e) {
            log.error("微信登录失败: {}", e.getMessage(), e);
            return ApiResponse.error("微信登录暂不可用，请稍后重试");
        }
    }

    /**
     * 图形验证码登录
     */
    @PostMapping("/captcha/login")
    public ApiResponse<LoginResponse> captchaLogin(@Valid @RequestBody CaptchaLoginRequest request) {
        try {
            log.info("图形验证码登录请求: phone={}", request.getPhone());
            LoginResponse result = userService.captchaLogin(request);
            return ApiResponse.success("登录成功", result);
        } catch (Exception e) {
            log.error("图形验证码登录失败: {}", e.getMessage(), e);
            return ApiResponse.error("登录失败: " + e.getMessage());
        }
    }

    /**
     * 手机号登录
     */
    @PostMapping("/phone/login")
    public ApiResponse<LoginResponse> phoneLogin(@Valid @RequestBody PhoneLoginRequest request) {
        try {
            log.info("手机号登录请求");
            LoginResponse result = userService.phoneLogin(request);
            return ApiResponse.success("登录成功", result);
        } catch (Exception e) {
            log.error("手机号登录失败: {}", e.getMessage(), e);
            return ApiResponse.error("登录失败: " + e.getMessage());
        }
    }

    /**
     * 发送短信验证码
     */
    @PostMapping("/sms/send")
    public ApiResponse<Void> sendSmsCode(@Valid @RequestBody SendSmsRequest request) {
        try {
            log.info("发送短信验证码请求");
            smsService.sendSmsCode(request.getPhone());
            return ApiResponse.success("验证码发送成功", null);
        } catch (Exception e) {
            log.error("发送短信验证码失败: {}", e.getMessage(), e);
            return ApiResponse.error("发送失败: " + e.getMessage());
        }
    }

    /**
     * 刷新token
     */
    @PostMapping("/refresh")
    public ApiResponse<String> refreshToken(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ApiResponse.error("无效的token格式");
            }

            String token = authHeader.substring(7);
            String newToken = jwtUtil.refreshToken(token);

            log.info("Token刷新成功");
            return ApiResponse.success("Token刷新成功", newToken);
        } catch (Exception e) {
            log.error("Token刷新失败: {}", e.getMessage(), e);
            return ApiResponse.error("Token刷新失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    public ApiResponse<LoginResponse.UserInfo> getCurrentUser(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ApiResponse.error("未登录");
            }

            String token = authHeader.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);

            User user = userService.getUserById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            return ApiResponse.success("获取用户信息成功", LoginResponse.UserInfo.fromUser(user));
        } catch (Exception e) {
            log.error("获取用户信息失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取用户信息失败: " + e.getMessage());
        }
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                Long userId = jwtUtil.getUserIdFromToken(token);
                log.info("用户退出登录: userId={}", userId);
            }

            // 注意：这里可以实现token黑名单机制
            // 目前简单返回成功，实际项目中可以将token加入Redis黑名单

            return ApiResponse.success("退出登录成功", null);
        } catch (Exception e) {
            log.error("退出登录失败: {}", e.getMessage(), e);
            return ApiResponse.error("退出登录失败: " + e.getMessage());
        }
    }
}
