package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 图片上传接口（任务 6.3）
 * POST /admin/upload/image
 */
@Slf4j
@RestController
@RequestMapping("/admin/upload")
public class AdminUploadController {

    /** 图片存储根目录，默认 ./images（相对于项目启动目录） */
    @Value("${app.upload.image-dir:./images}")
    private String imageBaseDir;

    /** 后端服务基础 URL，用于拼接返回的完整访问地址 */
    @Value("${app.base-url:http://localhost:8086/api}")
    private String baseUrl;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024L; // 5MB
    private static final List<String> ALLOWED_TYPES = Arrays.asList(
            "image/jpeg", "image/jpg", "image/png", "image/webp");

    @Data
    public static class UploadResult {
        /** 相对路径，如 banners/2026-05/abc123.jpg */
        private String relativePath;
        /** 完整访问 URL */
        private String url;
        /** 原始文件名 */
        private String originalName;
        /** 文件大小（字节） */
        private long size;
    }

    /**
     * 将配置的目录路径解析为绝对路径。
     * 若配置的是相对路径（如 ./images），则相对于 JVM 启动目录（user.dir）解析，
     * 而不是 Tomcat 工作目录，从而避免 Windows 下路径错误。
     */
    private Path resolveBaseDir() {
        Path base = Paths.get(imageBaseDir);
        if (base.isAbsolute()) {
            return base;
        }
        // 相对路径 → 相对于项目启动目录（即 backend/ 目录）
        return Paths.get(System.getProperty("user.dir")).resolve(imageBaseDir).normalize();
    }

    /**
     * 上传图片
     * POST /admin/upload/image?category=banners
     */
    @PostMapping("/image")
    public ApiResponse<UploadResult> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "uploads") String category) {
        try {
            // 1. 校验文件
            if (file.isEmpty()) {
                return ApiResponse.error("文件不能为空");
            }
            if (file.getSize() > MAX_FILE_SIZE) {
                return ApiResponse.error("文件大小不能超过 5MB");
            }
            String contentType = file.getContentType();
            if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
                return ApiResponse.error("仅支持 jpg / png / webp 格式");
            }

            // 2. 安全检查：防止路径遍历
            if (category.contains("..") || category.contains("/") || category.contains("\\")) {
                return ApiResponse.error("category 参数非法");
            }

            // 3. 生成存储路径：{imageBaseDir}/{category}/{yyyy-MM}/{uuid}.{ext}
            String ext = getExtension(file.getOriginalFilename(), contentType);
            String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
            String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            // relativePath 与旧数据格式保持一致：/images/{category}/{date}/{filename}
            // 小程序端和后台管理端统一用此路径拼接访问 URL
            String relativePath = "/images/" + category + "/" + dateDir + "/" + filename;
            // 文件系统存储路径（不含 /images/ 前缀，直接在 imageBaseDir 下）
            String storagePath = category + "/" + dateDir + "/" + filename;

            // 4. 解析为绝对路径并创建目录
            Path targetPath = resolveBaseDir().resolve(category).resolve(dateDir).resolve(filename);
            Files.createDirectories(targetPath.getParent());

            // 5. 使用 Files.copy 写入（避免 transferTo 在 Windows 内嵌 Tomcat 下的路径问题）
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }

            // 6. 构建返回结果
            UploadResult result = new UploadResult();
            // relativePath 格式：/images/banners/2026-05/xxx.jpg（与旧数据一致，可直接存入数据库）
            result.setRelativePath(relativePath);
            // url = baseUrl + relativePath，如 http://localhost:8086/api/images/banners/2026-05/xxx.jpg
            result.setUrl(baseUrl.replaceAll("/$", "") + relativePath);
            result.setOriginalName(file.getOriginalFilename());
            result.setSize(file.getSize());

            log.info("图片上传成功: absolutePath={}, relativePath={}, size={}",
                    targetPath, relativePath, file.getSize());
            return ApiResponse.success("上传成功", result);

        } catch (IOException e) {
            log.error("图片上传失败: {}", e.getMessage(), e);
            return ApiResponse.error("上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除图片
     * DELETE /admin/upload/image?path=banners/2026-05/abc.jpg
     */
    @DeleteMapping("/image")
    public ApiResponse<Void> deleteImage(@RequestParam String path) {
        try {
            // 安全检查
            if (path.contains("..")) {
                return ApiResponse.error("路径参数非法");
            }
            Path filePath = resolveBaseDir().resolve(path).normalize();
            // 二次校验：确保目标路径仍在 imageBaseDir 内
            if (!filePath.startsWith(resolveBaseDir())) {
                return ApiResponse.error("路径参数非法");
            }
            File file = filePath.toFile();
            if (!file.exists()) {
                return ApiResponse.error("文件不存在");
            }
            if (file.delete()) {
                log.info("图片删除成功: path={}", filePath);
                return ApiResponse.success("删除成功", null);
            } else {
                return ApiResponse.error("删除失败，请检查文件权限");
            }
        } catch (Exception e) {
            log.error("删除图片失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    private String getExtension(String originalFilename, String contentType) {
        if (originalFilename != null && originalFilename.contains(".")) {
            return originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
        }
        String ct = contentType.toLowerCase();
        if ("image/png".equals(ct)) return "png";
        if ("image/webp".equals(ct)) return "webp";
        return "jpg";
    }
}
