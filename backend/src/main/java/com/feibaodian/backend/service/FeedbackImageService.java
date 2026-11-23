package com.feibaodian.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class FeedbackImageService {
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024L;
    private static final Map<String, String> IMAGE_EXTENSIONS = Map.of(
            "image/jpeg", "jpg", "image/jpg", "jpg", "image/png", "png", "image/webp", "webp");
    private static final Pattern IMAGE_PATH = Pattern.compile(
            "/images/(feedback/\\d{4}-\\d{2}/[a-f0-9]{32}\\.(?:jpg|png|webp))$");

    private final Path imageBaseDir;
    private final String baseUrl;

    public FeedbackImageService(@Value("${app.upload.image-dir:./images}") String imageBaseDir,
                                @Value("${app.base-url:http://localhost:8094/api}") String baseUrl) {
        this.imageBaseDir = Paths.get(imageBaseDir).toAbsolutePath().normalize();
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    public Map<String, String> upload(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("截图不能为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("截图大小不能超过 5MB");
        }
        String contentType = file.getContentType();
        String extension = contentType == null ? null : IMAGE_EXTENSIONS.get(contentType.toLowerCase(Locale.ROOT));
        if (extension == null) {
            throw new IllegalArgumentException("截图仅支持 jpg / png / webp 格式");
        }

        // 与 WebConfig 的 /images/** 静态资源映射使用同一个目录。
        // 文件名完全由服务端生成，不使用客户端传入的路径或扩展名。
        String storagePath = "feedback/" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
                + "/" + UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path target = imageBaseDir.resolve(storagePath);
        Files.createDirectories(target.getParent());
        try (InputStream input = file.getInputStream()) {
            Files.copy(input, target);
        } catch (IOException e) {
            Files.deleteIfExists(target);
            throw e;
        }
        String relativePath = "/images/" + storagePath;
        return Map.of("relativePath", relativePath, "url", baseUrl + relativePath);
    }

    /** 防止旧客户端继续把临时路径写入反馈；只接受已上传截图的 HTTP(S) 地址。 */
    public void validateImages(List<String> images) {
        if (images == null) {
            return;
        }
        if (images.size() > 3) {
            throw new IllegalArgumentException("最多上传 3 张截图");
        }
        for (String image : images) {
            if (!isUploadedImage(image)) {
                throw new IllegalArgumentException("截图地址无效，请重新上传截图");
            }
        }
    }

    private boolean isUploadedImage(String image) {
        if (image == null || image.length() > 255) {
            return false;
        }
        try {
            URI uri = URI.create(image);
            if (!("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null || "tmp".equalsIgnoreCase(uri.getHost())
                    || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {
                return false;
            }
            Matcher matcher = IMAGE_PATH.matcher(uri.getPath());
            return matcher.find() && Files.isRegularFile(imageBaseDir.resolve(matcher.group(1)));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
