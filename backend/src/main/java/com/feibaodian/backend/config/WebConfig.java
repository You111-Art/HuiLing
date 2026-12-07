package com.feibaodian.backend.config;

import com.feibaodian.backend.interceptor.JwtInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
    
    private final com.feibaodian.backend.interceptor.AdminPermissionInterceptor adminPermissions;
    private final JwtInterceptor jwtInterceptor;

    @Value("${app.upload.image-dir:./images}")
    private String imageBaseDir;

    @Value("${app.cors.allowed-origins}")
    private String[] allowedOrigins;
    
    /**
     * 配置静态资源映射
     * 注意：路径是相对于 context-path（/api）之后的部分
     * 注册 /images/** → 实际访问 http://localhost:8094/api/images/**
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String absoluteImageDir = resolveAbsolutePath(imageBaseDir);

        // /images/** → {imageBaseDir}/**（支持子目录，如 banners/2026-05/xxx.jpg）
        registry.addResourceHandler("/images/**")
                .addResourceLocations(Paths.get(absoluteImageDir).toUri().toASCIIString().replaceAll("/+$", "") + "/",
                        "classpath:/static/images/")
                .setCachePeriod(3600);
    }

    private String resolveAbsolutePath(String dir) {
        java.nio.file.Path path = Paths.get(dir);
        if (path.isAbsolute()) {
            return path.toString();
        }
        return Paths.get(System.getProperty("user.dir")).resolve(dir).normalize().toString();
    }
    
    /**
     * 配置跨域
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
    
    /**
     * 配置拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminPermissions);
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/**",
                        "/integrations/handling-result",
                        "/admin/account/register",  // 管理员注册申请（无需登录）
                        "/admin/account/login",     // 管理员登录（无需登录）
                        "/error",
                        "/favicon.ico",
                        "/images/**",        // 图片静态资源（context-path 之后的路径）
                        "/home/**",
                        "/news",
                        "/news/**",
                        "/profile/page-settings",
                        "/test/**",
                        "/children-assistance/**",
                        "/town-culture/**",
                        "/elderly/**",
                        "/recruitment/jobs",
                        "/recruitment/jobs/**",
                        "/anti-fraud/**"
                );
    }
}
