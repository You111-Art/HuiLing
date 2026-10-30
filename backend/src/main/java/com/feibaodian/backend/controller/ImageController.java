package com.feibaodian.backend.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/images")
@Slf4j
public class ImageController {

    private static final String IMAGE_BASE_PATH = "./images/";

    /**
     * 获取轮播图图片
     */
    @GetMapping("/banners/{filename}")
    public ResponseEntity<Resource> getBannerImage(@PathVariable String filename) {
        try {
            log.debug("获取轮播图图片: {}", filename);
            
            Path imagePath = Paths.get(IMAGE_BASE_PATH + "banners/" + filename);
            File imageFile = imagePath.toFile();
            
            if (!imageFile.exists() || !imageFile.isFile()) {
                log.warn("轮播图图片不存在: {}", imagePath);
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new FileSystemResource(imageFile);
            
            // 根据文件扩展名设置Content-Type
            String contentType = getContentType(filename);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, contentType)
                    .header(HttpHeaders.CACHE_CONTROL, "max-age=3600") // 缓存1小时
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("获取轮播图图片失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 获取乡镇图片
     */
    @GetMapping("/towns/{filename}")
    public ResponseEntity<Resource> getTownImage(@PathVariable String filename) {
        try {
            log.debug("获取乡镇图片: {}", filename);
            
            Path imagePath = Paths.get(IMAGE_BASE_PATH + "towns/" + filename);
            File imageFile = imagePath.toFile();
            
            if (!imageFile.exists() || !imageFile.isFile()) {
                log.warn("乡镇图片不存在: {}", imagePath);
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new FileSystemResource(imageFile);
            String contentType = getContentType(filename);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, contentType)
                    .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("获取乡镇图片失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 通用图片获取接口
     */
    @GetMapping("/{category}/{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable String category, @PathVariable String filename) {
        try {
            log.debug("获取图片: {}/{}", category, filename);
            
            // 安全检查，防止路径遍历攻击
            if (category.contains("..") || filename.contains("..")) {
                log.warn("检测到路径遍历攻击: {}/{}", category, filename);
                return ResponseEntity.badRequest().build();
            }
            
            Path imagePath = Paths.get(IMAGE_BASE_PATH + category + "/" + filename);
            File imageFile = imagePath.toFile();
            
            if (!imageFile.exists() || !imageFile.isFile()) {
                log.warn("图片不存在: {}", imagePath);
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new FileSystemResource(imageFile);
            String contentType = getContentType(filename);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, contentType)
                    .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("获取图片失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 根据文件扩展名获取Content-Type
     */
    private String getContentType(String filename) {
        String extension = filename.toLowerCase();
        if (extension.endsWith(".jpg") || extension.endsWith(".jpeg")) {
            return MediaType.IMAGE_JPEG_VALUE;
        } else if (extension.endsWith(".png")) {
            return MediaType.IMAGE_PNG_VALUE;
        } else if (extension.endsWith(".gif")) {
            return MediaType.IMAGE_GIF_VALUE;
        } else if (extension.endsWith(".webp")) {
            return "image/webp";
        } else {
            return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
    }
}
