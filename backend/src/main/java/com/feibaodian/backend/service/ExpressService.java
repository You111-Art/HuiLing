package com.feibaodian.backend.service;

import com.feibaodian.backend.entity.ExpressPackage;
import com.feibaodian.backend.entity.ExpressTrack;
import com.feibaodian.backend.repository.ExpressPackageRepository;
import com.feibaodian.backend.repository.ExpressTrackRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpressService {
    
    private final ExpressPackageRepository packageRepository;
    private final ExpressTrackRepository trackRepository;
    
    /**
     * 根据快递单号查询包裹信息
     */
    public Optional<ExpressPackage> getPackageByTrackingNumber(String trackingNumber) {
        return packageRepository.findByTrackingNumber(trackingNumber);
    }
    
    /**
     * 获取用户的包裹列表
     */
    public Page<ExpressPackage> getUserPackages(Long userId, 
                                               ExpressPackage.PackageStatus status,
                                               Pageable pageable) {
        if (status != null) {
            return packageRepository.findByUserIdAndStatus(userId, status, pageable);
        }
        return packageRepository.findByUserId(userId, pageable);
    }
    
    /**
     * 搜索包裹
     */
    public Page<ExpressPackage> searchPackages(String keyword,
                                              String companyCode,
                                              ExpressPackage.PackageStatus status,
                                              Pageable pageable) {
        return packageRepository.searchPackages(keyword, companyCode, status, pageable);
    }
    
    /**
     * 添加包裹到用户跟踪列表
     */
    @Transactional
    public ExpressPackage addPackageToUser(Long userId, String trackingNumber) {
        // 检查包裹是否已存在
        Optional<ExpressPackage> existingPackage = packageRepository.findByTrackingNumber(trackingNumber);
        
        if (existingPackage.isPresent()) {
            ExpressPackage pkg = existingPackage.get();
            if (pkg.getUserId() == null) {
                // 如果包裹存在但未绑定用户，则绑定到当前用户
                pkg.setUserId(userId);
                return packageRepository.save(pkg);
            } else if (pkg.getUserId().equals(userId)) {
                // 如果已绑定到当前用户，直接返回
                return pkg;
            } else {
                throw new RuntimeException("该快递单号已被其他用户添加");
            }
        } else {
            // 如果包裹不存在，创建新的包裹记录
            ExpressPackage newPackage = new ExpressPackage();
            newPackage.setUserId(userId);
            newPackage.setTrackingNumber(trackingNumber);
            newPackage.setStatus(ExpressPackage.PackageStatus.PENDING);
            newPackage.setLastUpdate(LocalDateTime.now());
            
            // 这里可以调用第三方快递API获取包裹信息
            // updatePackageFromThirdParty(newPackage);
            
            return packageRepository.save(newPackage);
        }
    }
    
    /**
     * 获取包裹的跟踪记录
     */
    public List<ExpressTrack> getPackageTrackingHistory(String trackingNumber) {
        return trackRepository.findByTrackingNumberOrderByTrackTimeDesc(trackingNumber);
    }
    
    /**
     * 获取包裹的跟踪记录（通过包裹ID）
     */
    public List<ExpressTrack> getPackageTrackingHistoryById(Long packageId) {
        return trackRepository.findByPackageIdOrderByTrackTimeDesc(packageId);
    }
    
    /**
     * 更新包裹状态
     */
    @Transactional
    public ExpressPackage updatePackageStatus(String trackingNumber, 
                                             ExpressPackage.PackageStatus status,
                                             String statusText,
                                             String currentLocation) {
        ExpressPackage pkg = packageRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new RuntimeException("包裹不存在"));
        
        pkg.setStatus(status);
        pkg.setStatusText(statusText);
        pkg.setCurrentLocation(currentLocation);
        pkg.setLastUpdate(LocalDateTime.now());
        
        // 如果是已签收状态，设置签收时间
        if (status == ExpressPackage.PackageStatus.DELIVERED) {
            pkg.setActualDelivery(LocalDateTime.now());
        }
        
        return packageRepository.save(pkg);
    }
    
    /**
     * 添加跟踪记录
     */
    @Transactional
    public ExpressTrack addTrackingRecord(Long packageId,
                                         String trackingNumber,
                                         LocalDateTime trackTime,
                                         String location,
                                         String status,
                                         String operator,
                                         String remark) {
        ExpressTrack track = new ExpressTrack();
        track.setPackageId(packageId);
        track.setTrackingNumber(trackingNumber);
        track.setTrackTime(trackTime);
        track.setLocation(location);
        track.setStatus(status);
        track.setOperator(operator);
        track.setRemark(remark);
        
        return trackRepository.save(track);
    }
    
    /**
     * 从第三方API更新包裹信息（模拟方法）
     */
    private void updatePackageFromThirdParty(ExpressPackage pkg) {
        // 这里应该调用真实的快递公司API
        // 例如：顺丰、圆通、中通等的API
        
        // 模拟设置一些基本信息
        pkg.setCompanyCode("SF");
        pkg.setCompanyName("顺丰速运");
        pkg.setStatusText("运输中");
        pkg.setCurrentLocation("分拣中心");
    }
    
    /**
     * 删除用户的包裹跟踪
     */
    @Transactional
    public void removePackageFromUser(Long userId, String trackingNumber) {
        ExpressPackage pkg = packageRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new RuntimeException("包裹不存在"));
        
        if (!pkg.getUserId().equals(userId)) {
            throw new RuntimeException("无权限操作此包裹");
        }
        
        // 只是解除用户绑定，不删除包裹记录
        pkg.setUserId(null);
        packageRepository.save(pkg);
    }
    
    /**
     * 获取包裹详情
     */
    public Optional<ExpressPackage> getPackageById(Long id) {
        return packageRepository.findById(id);
    }
}
