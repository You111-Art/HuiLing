package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.HomeBanner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface HomeBannerRepository extends JpaRepository<HomeBanner, Long> {

    /**
     * 查询启用状态的轮播图，按排序权重倒序排列
     */
    @Query("SELECT h FROM HomeBanner h WHERE h.status = 'ACTIVE' ORDER BY h.sortOrder DESC, h.createdAt DESC")
    List<HomeBanner> findActiveBannersOrderBySortOrder();

    /**
     * 根据状态查询轮播图
     */
    List<HomeBanner> findByStatusOrderBySortOrderDescCreatedAtDesc(HomeBanner.BannerStatus status);
}
