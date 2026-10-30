package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.ExpressPackage;
import com.feibaodian.backend.entity.ExpressTrack;
import com.feibaodian.backend.repository.ExpressPackageRepository;
import com.feibaodian.backend.repository.ExpressTrackRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 快递管理 Admin 接口（任务 6.6）
 *
 * POST /admin/express/tracks          — 新增轨迹记录
 * PUT  /admin/express/tracks/{id}     — 编辑轨迹记录
 * DELETE /admin/express/tracks/{id}   — 删除轨迹记录
 * PUT  /admin/express/packages/{trackingNumber}/status — 更新包裹当前状态
 */
@Slf4j
@RestController
@RequestMapping("/admin/express")
@RequiredArgsConstructor
public class AdminExpressController {

    private final ExpressPackageRepository packageRepository;
    private final ExpressTrackRepository trackRepository;

    // ==================== 轨迹管理 ====================

    @Data
    public static class AddTrackRequest {
        @NotNull(message = "packageId 不能为空")
        private Long packageId;
        @NotBlank(message = "trackingNumber 不能为空")
        private String trackingNumber;
        @NotNull(message = "trackTime 不能为空")
        private LocalDateTime trackTime;
        private String location;
        @NotBlank(message = "status 不能为空")
        private String status;
        private String operator;
        private String phone;
        private String remark;
        /** 是否同步更新包裹的 currentStatus 和 currentLocation */
        private boolean syncPackageStatus = false;
    }

    /**
     * 新增快递轨迹记录
     * POST /admin/express/tracks
     */
    @PostMapping("/tracks")
    public ApiResponse<ExpressTrack> addTrack(@Valid @RequestBody AddTrackRequest request) {
        try {
            // 验证包裹存在
            ExpressPackage pkg = packageRepository.findById(request.getPackageId())
                    .orElseThrow(() -> new RuntimeException("包裹不存在，packageId=" + request.getPackageId()));

            ExpressTrack track = new ExpressTrack();
            track.setPackageId(request.getPackageId());
            track.setTrackingNumber(request.getTrackingNumber());
            track.setTrackTime(request.getTrackTime());
            track.setLocation(request.getLocation());
            track.setStatus(request.getStatus());
            track.setOperator(request.getOperator());
            track.setPhone(request.getPhone());
            track.setRemark(request.getRemark());

            ExpressTrack saved = trackRepository.save(track);

            // 同步更新包裹状态
            if (request.isSyncPackageStatus()) {
                pkg.setStatusText(request.getStatus());
                pkg.setCurrentLocation(request.getLocation());
                pkg.setLastUpdate(LocalDateTime.now());
                packageRepository.save(pkg);
                log.info("同步更新包裹状态: trackingNumber={}, status={}", request.getTrackingNumber(), request.getStatus());
            }

            log.info("新增快递轨迹: trackId={}, trackingNumber={}", saved.getId(), request.getTrackingNumber());
            return ApiResponse.success("新增成功", saved);
        } catch (Exception e) {
            log.error("新增快递轨迹失败: {}", e.getMessage(), e);
            return ApiResponse.error("新增失败: " + e.getMessage());
        }
    }

    /**
     * 编辑快递轨迹记录
     * PUT /admin/express/tracks/{id}
     */
    @PutMapping("/tracks/{id}")
    public ApiResponse<ExpressTrack> updateTrack(@PathVariable Long id, @RequestBody AddTrackRequest body) {
        try {
            ExpressTrack track = trackRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("轨迹记录不存在"));
            if (body.getTrackTime() != null) track.setTrackTime(body.getTrackTime());
            if (body.getLocation() != null) track.setLocation(body.getLocation());
            if (body.getStatus() != null) track.setStatus(body.getStatus());
            if (body.getOperator() != null) track.setOperator(body.getOperator());
            if (body.getPhone() != null) track.setPhone(body.getPhone());
            if (body.getRemark() != null) track.setRemark(body.getRemark());
            ExpressTrack saved = trackRepository.save(track);
            log.info("更新快递轨迹: trackId={}", id);
            return ApiResponse.success("更新成功", saved);
        } catch (Exception e) {
            log.error("更新快递轨迹失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除快递轨迹记录
     * DELETE /admin/express/tracks/{id}
     */
    @DeleteMapping("/tracks/{id}")
    public ApiResponse<Void> deleteTrack(@PathVariable Long id) {
        try {
            trackRepository.deleteById(id);
            log.info("删除快递轨迹: trackId={}", id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除快递轨迹失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 查询包裹的所有轨迹（管理员视角，无权限限制）
     * GET /admin/express/packages/{trackingNumber}/tracks
     */
    @GetMapping("/packages/{trackingNumber}/tracks")
    public ApiResponse<List<ExpressTrack>> getPackageTracks(@PathVariable String trackingNumber) {
        try {
            List<ExpressTrack> tracks = trackRepository
                    .findByTrackingNumberOrderByTrackTimeDesc(trackingNumber);
            return ApiResponse.success(tracks);
        } catch (Exception e) {
            log.error("查询快递轨迹失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询失败: " + e.getMessage());
        }
    }

    // ==================== 包裹状态更新 ====================

    @Data
    public static class UpdatePackageStatusRequest {
        @NotBlank(message = "status 不能为空")
        private String status;
        private String statusText;
        private String currentLocation;
    }

    /**
     * 更新包裹当前状态
     * PUT /admin/express/packages/{trackingNumber}/status
     */
    @PutMapping("/packages/{trackingNumber}/status")
    public ApiResponse<ExpressPackage> updatePackageStatus(
            @PathVariable String trackingNumber,
            @Valid @RequestBody UpdatePackageStatusRequest request) {
        try {
            ExpressPackage pkg = packageRepository.findByTrackingNumber(trackingNumber)
                    .orElseThrow(() -> new RuntimeException("包裹不存在: " + trackingNumber));

            ExpressPackage.PackageStatus newStatus =
                    ExpressPackage.PackageStatus.valueOf(request.getStatus().toUpperCase());
            pkg.setStatus(newStatus);
            if (request.getStatusText() != null) pkg.setStatusText(request.getStatusText());
            if (request.getCurrentLocation() != null) pkg.setCurrentLocation(request.getCurrentLocation());
            pkg.setLastUpdate(LocalDateTime.now());

            if (newStatus == ExpressPackage.PackageStatus.DELIVERED) {
                pkg.setActualDelivery(LocalDateTime.now());
            }

            ExpressPackage saved = packageRepository.save(pkg);
            log.info("更新包裹状态: trackingNumber={}, status={}", trackingNumber, newStatus);
            return ApiResponse.success("状态更新成功", saved);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error("无效的状态值: " + request.getStatus() +
                    "，可选值: PENDING/PICKED_UP/IN_TRANSIT/OUT_FOR_DELIVERY/DELIVERED/EXCEPTION/RETURNED");
        } catch (Exception e) {
            log.error("更新包裹状态失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }
}
