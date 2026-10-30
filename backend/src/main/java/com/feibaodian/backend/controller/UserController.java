package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.User;
import com.feibaodian.backend.service.UserService;
import com.feibaodian.backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    private final JwtUtil jwtUtil;
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    public ApiResponse<User> getUserProfile(HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            User user = userService.getUserById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            return ApiResponse.success(user);
        } catch (Exception e) {
            log.error("获取用户信息失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取用户信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新用户资料
     */
    @PutMapping("/profile")
    public ApiResponse<User> updateUserProfile(@Valid @RequestBody User updateData, 
                                              HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            User updatedUser = userService.updateUserProfile(userId, updateData);
            return ApiResponse.success("更新成功", updatedUser);
        } catch (Exception e) {
            log.error("更新用户资料失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 上传用户头像
     * POST /user/avatar
     * 保存到 images/avatars/ 目录（与 ImageController 的 /images/{category}/{filename} 访问路径对应）
     */
    @PostMapping("/avatar")
    public ApiResponse<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file,
                                                         HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            userService.getUserById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            if (file.isEmpty()) {
                return ApiResponse.error("文件不能为空");
            }
            if (file.getSize() > 5 * 1024 * 1024L) {
                return ApiResponse.error("头像大小不能超过 5MB");
            }
            String contentType = file.getContentType();
            if (contentType == null || !(contentType.equalsIgnoreCase("image/jpeg")
                    || contentType.equalsIgnoreCase("image/jpg")
                    || contentType.equalsIgnoreCase("image/png")
                    || contentType.equalsIgnoreCase("image/webp"))) {
                return ApiResponse.error("仅支持 jpg / png / webp 格式");
            }

            // 生成存储文件名：avatars/{uuid}.{ext}
            String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
            String ext = originalName.contains(".")
                    ? originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase()
                    : "jpg";
            if (ext.isEmpty() || ext.length() > 5) {
                ext = "jpg";
            }
            String filename = java.util.UUID.randomUUID().toString().replace("-", "") + "." + ext;

            // 保存到 ./images/avatars/（相对于 JVM 启动目录，与 ImageController 读取路径一致）
            java.nio.file.Path target = java.nio.file.Paths.get("images", "avatars", filename);
            java.nio.file.Files.createDirectories(target.getParent());
            try (java.io.InputStream in = file.getInputStream()) {
                java.nio.file.Files.copy(in, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }

            // 更新用户头像（存相对路径，前端拼接 baseURL 访问）
            String relativePath = "/images/avatars/" + filename;
            User update = new User();
            update.setAvatar(relativePath);
            User updatedUser = userService.updateUserProfile(userId, update);

            // 返回相对路径和完整 URL
            Map<String, String> result = new HashMap<>();
            result.put("relativePath", relativePath);
            result.put("url", updatedUser.getAvatar());

            log.info("头像上传成功: userId={}, path={}", userId, target.toAbsolutePath());
            return ApiResponse.success("上传成功", result);
        } catch (Exception e) {
            log.error("头像上传失败: {}", e.getMessage(), e);
            return ApiResponse.error("头像上传失败: " + e.getMessage());
        }
    }

    /**
     * 从请求中获取当前用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserIdFromToken(token);
    }
}
