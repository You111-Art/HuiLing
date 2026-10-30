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
@RequestMapping("/static")
@Slf4j
public class StaticResourceController {

    /**
     * 提供静态图片资源访问
     */
    @GetMapping("/images/{folder}/{filename:.+}")
    public ResponseEntity<Resource> getImage(
            @PathVariable String folder,
            @PathVariable String filename) {
        
        try {
            // 构建文件路径
            Path filePath = Paths.get("images", folder, filename);
            File file = filePath.toFile();
            
            log.info("尝试访问图片文件: {}", file.getAbsolutePath());
            
            if (!file.exists()) {
                log.error("图片文件不存在: {}", file.getAbsolutePath());
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new FileSystemResource(file);
            
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_JPEG);
            headers.setCacheControl("max-age=3600"); // 缓存1小时
            
            log.info("成功返回图片文件: {}", file.getAbsolutePath());
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("获取图片文件失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 测试图片文件是否存在
     */
    @GetMapping("/test/images/{folder}/{filename:.+}")
    public ResponseEntity<String> testImage(
            @PathVariable String folder,
            @PathVariable String filename) {
        
        try {
            Path filePath = Paths.get("images", folder, filename);
            File file = filePath.toFile();
            
            log.info("测试图片文件: {}", file.getAbsolutePath());
            
            if (file.exists()) {
                return ResponseEntity.ok("图片文件存在: " + file.getAbsolutePath() + 
                                       ", 大小: " + file.length() + " bytes");
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            log.error("测试图片文件失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
