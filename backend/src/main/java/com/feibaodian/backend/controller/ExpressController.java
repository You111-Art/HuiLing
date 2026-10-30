package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.ExpressPackage;
import com.feibaodian.backend.entity.ExpressTrack;
import com.feibaodian.backend.service.ExpressService;
import com.feibaodian.backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/express")
@RequiredArgsConstructor
public class ExpressController {
    
    private final ExpressService expressService;
    private final JwtUtil jwtUtil;
    
    /**
     * 根据快递单号查询包裹信息
     */
    @GetMapping("/track/{trackingNumber}")
    public ApiResponse<ExpressPackage> trackPackage(@PathVariable @NotBlank String trackingNumber) {
        try {
            ExpressPackage pkg = expressService.getPackageByTrackingNumber(trackingNumber)
                    .orElseThrow(() -> new RuntimeException("未找到该快递单号的信息"));
            return ApiResponse.success(pkg);
        } catch (Exception e) {
            log.error("查询快递信息失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取快递跟踪历史
     */
    @GetMapping("/track/{trackingNumber}/history")
    public ApiResponse<List<ExpressTrack>> getTrackingHistory(@PathVariable @NotBlank String trackingNumber) {
        try {
            List<ExpressTrack> tracks = expressService.getPackageTrackingHistory(trackingNumber);
            return ApiResponse.success(tracks);
        } catch (Exception e) {
            log.error("获取跟踪历史失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取跟踪历史失败: " + e.getMessage());
        }
    }
    
    /**
     * 添加快递到用户跟踪列表
     */
    @PostMapping("/add")
    public ApiResponse<ExpressPackage> addPackageToUser(
            @RequestParam @NotBlank String trackingNumber,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            ExpressPackage pkg = expressService.addPackageToUser(userId, trackingNumber);
            return ApiResponse.success("添加成功", pkg);
        } catch (Exception e) {
            log.error("添加快递失败: {}", e.getMessage(), e);
            return ApiResponse.error("添加失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户的快递列表
     */
    @GetMapping("/my-packages")
    public ApiResponse<Page<ExpressPackage>> getUserPackages(
            @RequestParam(required = false) ExpressPackage.PackageStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "lastUpdate"));
            
            Page<ExpressPackage> packages = expressService.getUserPackages(userId, status, pageable);
            return ApiResponse.success(packages);
        } catch (Exception e) {
            log.error("获取用户快递列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取快递列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 搜索快递包裹
     */
    @GetMapping("/search")
    public ApiResponse<Page<ExpressPackage>> searchPackages(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String companyCode,
            @RequestParam(required = false) ExpressPackage.PackageStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "lastUpdate"));
            Page<ExpressPackage> packages = expressService.searchPackages(keyword, companyCode, status, pageable);
            return ApiResponse.success(packages);
        } catch (Exception e) {
            log.error("搜索快递包裹失败: {}", e.getMessage(), e);
            return ApiResponse.error("搜索失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取包裹详情
     */
    @GetMapping("/packages/{id}")
    public ApiResponse<ExpressPackage> getPackageById(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            ExpressPackage pkg = expressService.getPackageById(id)
                    .orElseThrow(() -> new RuntimeException("包裹不存在"));
            
            // 验证权限
            if (pkg.getUserId() != null && !pkg.getUserId().equals(userId)) {
                return ApiResponse.error("无权限查看此包裹");
            }
            
            return ApiResponse.success(pkg);
        } catch (Exception e) {
            log.error("获取包裹详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取包裹详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取包裹的跟踪记录
     */
    @GetMapping("/packages/{id}/tracks")
    public ApiResponse<List<ExpressTrack>> getPackageTrackingHistoryById(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            ExpressPackage pkg = expressService.getPackageById(id)
                    .orElseThrow(() -> new RuntimeException("包裹不存在"));
            
            // 验证权限
            if (pkg.getUserId() != null && !pkg.getUserId().equals(userId)) {
                return ApiResponse.error("无权限查看此包裹");
            }
            
            List<ExpressTrack> tracks = expressService.getPackageTrackingHistoryById(id);
            return ApiResponse.success(tracks);
        } catch (Exception e) {
            log.error("获取包裹跟踪记录失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取跟踪记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 从用户跟踪列表中移除快递
     */
    @DeleteMapping("/remove")
    public ApiResponse<Void> removePackageFromUser(
            @RequestParam @NotBlank String trackingNumber,
            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            expressService.removePackageFromUser(userId, trackingNumber);
            return ApiResponse.success("移除成功", null);
        } catch (Exception e) {
            log.error("移除快递失败: {}", e.getMessage(), e);
            return ApiResponse.error("移除失败: " + e.getMessage());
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
