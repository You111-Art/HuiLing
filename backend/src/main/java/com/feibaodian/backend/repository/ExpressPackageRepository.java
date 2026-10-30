package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.ExpressPackage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExpressPackageRepository extends JpaRepository<ExpressPackage, Long> {
    
    /**
     * 根据快递单号查找包裹
     */
    Optional<ExpressPackage> findByTrackingNumber(String trackingNumber);
    
    /**
     * 根据用户ID查找包裹
     */
    Page<ExpressPackage> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 根据用户ID和状态查找包裹
     */
    Page<ExpressPackage> findByUserIdAndStatus(Long userId, ExpressPackage.PackageStatus status, Pageable pageable);
    
    /**
     * 根据快递公司代码查找包裹
     */
    Page<ExpressPackage> findByCompanyCode(String companyCode, Pageable pageable);
    
    /**
     * 根据状态查找包裹
     */
    Page<ExpressPackage> findByStatus(ExpressPackage.PackageStatus status, Pageable pageable);
    
    /**
     * 根据收件人姓名模糊查询
     */
    @Query("SELECT e FROM ExpressPackage e WHERE e.receiverName LIKE %:receiverName%")
    Page<ExpressPackage> findByReceiverNameContaining(@Param("receiverName") String receiverName, Pageable pageable);
    
    /**
     * 根据收件人电话查找包裹
     */
    Page<ExpressPackage> findByReceiverPhone(String receiverPhone, Pageable pageable);
    
    /**
     * 检查快递单号是否存在
     */
    boolean existsByTrackingNumber(String trackingNumber);
    
    /**
     * 统计用户的包裹数量
     */
    @Query("SELECT COUNT(e) FROM ExpressPackage e WHERE e.userId = :userId")
    Long countByUserId(@Param("userId") Long userId);
    
    /**
     * 综合搜索包裹
     */
    @Query("SELECT e FROM ExpressPackage e WHERE " +
           "(:keyword IS NULL OR e.trackingNumber LIKE %:keyword% OR e.receiverName LIKE %:keyword% OR e.senderName LIKE %:keyword%) AND " +
           "(:companyCode IS NULL OR e.companyCode = :companyCode) AND " +
           "(:status IS NULL OR e.status = :status)")
    Page<ExpressPackage> searchPackages(@Param("keyword") String keyword,
                                       @Param("companyCode") String companyCode,
                                       @Param("status") ExpressPackage.PackageStatus status,
                                       Pageable pageable);
}
