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

    private final ChildrenAssistanceApplicationRepository applicationRepository;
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

    /**
     * 检查表是否存在
     */
    @GetMapping("/check-table")
    public ApiResponse<String> checkTableExists() {
        try {
            Query query = entityManager.createNativeQuery(
                "SELECT COUNT(*) FROM information_schema.tables " +
                "WHERE table_schema = 'smartcity' AND table_name = 'children_assistance_applications'"
            );
            Object result = query.getSingleResult();
            log.info("表存在检查结果：{}", result);
            
            if ("1".equals(result.toString())) {
                return ApiResponse.success("表 children_assistance_applications 存在");
            } else {
                return ApiResponse.error("表 children_assistance_applications 不存在");
            }
        } catch (Exception e) {
            log.error("检查表存在性失败", e);
            return ApiResponse.error("检查表失败：" + e.getMessage());
        }
    }

    /**
     * 查看表结构
     */
    @GetMapping("/table-structure")
    public ApiResponse<String> getTableStructure() {
        try {
            Query query = entityManager.createNativeQuery(
                "DESCRIBE children_assistance_applications"
            );
            @SuppressWarnings("unchecked")
            List<Object[]> results = query.getResultList();
            
            log.info("表结构查询成功，字段数：{}", results.size());
            return ApiResponse.success("表结构查询成功，字段数：" + results.size());
        } catch (Exception e) {
            log.error("查询表结构失败", e);
            return ApiResponse.error("查询表结构失败：" + e.getMessage());
        }
    }

    /**
     * 测试插入简单记录
     */
    @PostMapping("/test-insert")
    public ApiResponse<String> testInsert() {
        try {
            ChildrenAssistanceApplication testApp = new ChildrenAssistanceApplication();
            testApp.setUserId(999L);
            testApp.setChildName("测试儿童");
            testApp.setChildAge(8);
            testApp.setGuardianName("测试监护人");
            testApp.setGuardianPhone("13800138000");
            testApp.setFamilyAddress("测试地址");
            testApp.setProgramType("生活补贴");
            testApp.setSituationDescription("测试情况描述");
            testApp.setStatus(ChildrenAssistanceApplication.ApplicationStatus.PENDING);
            testApp.setCreatedAt(LocalDateTime.now());
            testApp.setUpdatedAt(LocalDateTime.now());

            log.info("准备保存测试记录：{}", testApp);
            ChildrenAssistanceApplication saved = applicationRepository.save(testApp);
            log.info("测试记录保存成功，ID：{}，申请编号：{}", saved.getId(), saved.getApplicationNo());

            return ApiResponse.success("测试插入成功，ID：" + saved.getId());
        } catch (Exception e) {
            log.error("测试插入失败", e);
            return ApiResponse.error("测试插入失败：" + e.getMessage());
        }
    }

    /**
     * 查询所有记录数量
     */
    @GetMapping("/count-records")
    public ApiResponse<String> countRecords() {
        try {
            long count = applicationRepository.count();
            log.info("当前记录总数：{}", count);
            return ApiResponse.success("当前记录总数：" + count);
        } catch (Exception e) {
            log.error("查询记录数量失败", e);
            return ApiResponse.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 清理测试数据
     */
    @DeleteMapping("/cleanup-test-data")
    public ApiResponse<String> cleanupTestData() {
        try {
            List<ChildrenAssistanceApplication> testRecords = 
                applicationRepository.findByUserId(999L);
            
            if (!testRecords.isEmpty()) {
                applicationRepository.deleteAll(testRecords);
                log.info("清理了 {} 条测试记录", testRecords.size());
                return ApiResponse.success("清理了 " + testRecords.size() + " 条测试记录");
            } else {
                return ApiResponse.success("没有找到测试记录");
            }
        } catch (Exception e) {
            log.error("清理测试数据失败", e);
            return ApiResponse.error("清理失败：" + e.getMessage());
        }
    }
}
