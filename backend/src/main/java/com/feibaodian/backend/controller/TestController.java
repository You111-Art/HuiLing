package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.ChildrenAssistanceApplication;
import com.feibaodian.backend.repository.ChildrenAssistanceApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 测试控制器 - 用于调试数据库连接和表结构
 */
@Slf4j
@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestController {

    private final EntityManager entityManager;

    /**
     * 测试数据库连接
     */
    @GetMapping("/db-connection")
    public ApiResponse<String> testDatabaseConnection() {
        try {
            Query query = entityManager.createNativeQuery("SELECT 1");
            Object result = query.getSingleResult();
            log.info("数据库连接测试成功，结果：{}", result);
            return ApiResponse.success("数据库连接正常");
        } catch (Exception e) {
            log.error("数据库连接测试失败", e);
            return ApiResponse.error("数据库连接失败：" + e.getMessage());
        }
    }

}
