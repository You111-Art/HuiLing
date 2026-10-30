package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.Town;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 乡镇信息Repository
 */
@Repository
public interface TownRepository extends JpaRepository<Town, Long> {
    
    /**
     * 根据状态查询乡镇列表
     */
    List<Town> findByStatusOrderBySortOrderDescIdAsc(Town.TownStatus status);
    
    /**
     * 分页查询乡镇列表
     */
    Page<Town> findByStatusOrderBySortOrderDescIdAsc(Town.TownStatus status, Pageable pageable);
    
    /**
     * 根据名称模糊查询
     */
    List<Town> findByNameContainingAndStatusOrderBySortOrderDescIdAsc(String name, Town.TownStatus status);
    
    /**
     * 根据产业查询
     */
    List<Town> findByIndustryContainingAndStatusOrderBySortOrderDescIdAsc(String industry, Town.TownStatus status);
    
    /**
     * 根据特色关键词搜索（在features、attractions、specialties中搜索）
     */
    @Query("SELECT t FROM Town t WHERE t.status = :status AND " +
           "(t.name LIKE %:keyword% OR " +
           "t.shortDesc LIKE %:keyword% OR " +
           "t.description LIKE %:keyword% OR " +
           "t.industry LIKE %:keyword% OR " +
           "t.location LIKE %:keyword%) " +
           "ORDER BY t.sortOrder DESC, t.id ASC")
    List<Town> searchByKeyword(@Param("keyword") String keyword, @Param("status") Town.TownStatus status);
    
    /**
     * 获取热门乡镇（按浏览量排序）
     */
    List<Town> findTop10ByStatusOrderByViewCountDescIdAsc(Town.TownStatus status);
    
    /**
     * 增加浏览次数
     */
    @Modifying
    @Query("UPDATE Town t SET t.viewCount = t.viewCount + 1 WHERE t.id = :id")
    void incrementViewCount(@Param("id") Long id);
    
    /**
     * 根据名称查找乡镇（不区分大小写）
     */
    Optional<Town> findByNameIgnoreCaseAndStatus(String name, Town.TownStatus status);
    
    /**
     * 统计乡镇数量
     */
    long countByStatus(Town.TownStatus status);

    /** 管理员分页搜索（支持关键字 + 状态字符串） */
    @Query("SELECT t FROM Town t WHERE " +
           "(:keyword IS NULL OR t.name LIKE %:keyword% OR t.shortDesc LIKE %:keyword%) AND " +
           "(:status IS NULL OR CAST(t.status AS string) = :status)")
    Page<Town> adminSearch(@Param("keyword") String keyword,
                           @Param("status") String status,
                           Pageable pageable);
}
