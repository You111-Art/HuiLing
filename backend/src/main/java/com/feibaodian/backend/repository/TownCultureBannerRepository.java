package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.TownCultureBanner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 乡镇风采轮播图Repository
 */
@Repository
public interface TownCultureBannerRepository extends JpaRepository<TownCultureBanner, Long> {
    
    /**
     * 根据状态查询轮播图列表（按排序权重倒序）
     */
    List<TownCultureBanner> findByStatusOrderBySortOrderDescIdAsc(TownCultureBanner.BannerStatus status);
    
    /**
     * 查询当前有效的轮播图（在展示时间范围内且状态为ACTIVE）
     */
    @Query("SELECT b FROM TownCultureBanner b WHERE b.status = :status AND " +
           "(b.startTime IS NULL OR b.startTime <= :currentTime) AND " +
           "(b.endTime IS NULL OR b.endTime >= :currentTime) " +
           "ORDER BY b.sortOrder DESC, b.id ASC")
    List<TownCultureBanner> findActiveBanners(
            @Param("status") TownCultureBanner.BannerStatus status,
            @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 根据链接类型查询轮播图
     */
    List<TownCultureBanner> findByLinkTypeAndStatusOrderBySortOrderDescIdAsc(
            TownCultureBanner.LinkType linkType, 
            TownCultureBanner.BannerStatus status);
    
    /**
     * 根据目标ID查询轮播图
     */
    List<TownCultureBanner> findByTargetIdAndStatusOrderBySortOrderDescIdAsc(
            Long targetId, 
            TownCultureBanner.BannerStatus status);
    
    /**
     * 增加点击次数
     */
    @Modifying
    @Query("UPDATE TownCultureBanner b SET b.clickCount = b.clickCount + 1 WHERE b.id = :id")
    void incrementClickCount(@Param("id") Long id);
    
    /**
     * 统计轮播图数量
     */
    long countByStatus(TownCultureBanner.BannerStatus status);
    
    /**
     * 获取最大排序权重
     */
    @Query("SELECT COALESCE(MAX(b.sortOrder), 0) FROM TownCultureBanner b")
    Integer getMaxSortOrder();
}
