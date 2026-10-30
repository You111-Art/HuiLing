package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.Attraction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * 景点信息Repository
 */
@Repository
public interface AttractionRepository extends JpaRepository<Attraction, Long> {
    
    /**
     * 根据状态查询景点列表
     */
    List<Attraction> findByStatusOrderBySortOrderDescIdAsc(Attraction.AttractionStatus status);
    
    /**
     * 分页查询景点列表
     */
    Page<Attraction> findByStatusOrderBySortOrderDescIdAsc(Attraction.AttractionStatus status, Pageable pageable);
    
    /**
     * 根据乡镇ID查询景点
     */
    List<Attraction> findByTownIdAndStatusOrderBySortOrderDescIdAsc(Long townId, Attraction.AttractionStatus status);
    
    /**
     * 根据景点类型查询
     */
    List<Attraction> findByTypeAndStatusOrderBySortOrderDescIdAsc(String type, Attraction.AttractionStatus status);
    
    /**
     * 根据名称模糊查询
     */
    List<Attraction> findByNameContainingAndStatusOrderBySortOrderDescIdAsc(String name, Attraction.AttractionStatus status);
    
    /**
     * 根据关键词搜索景点
     */
    @Query("SELECT a FROM Attraction a WHERE a.status = :status AND " +
           "(a.name LIKE %:keyword% OR " +
           "a.shortDesc LIKE %:keyword% OR " +
           "a.description LIKE %:keyword% OR " +
           "a.type LIKE %:keyword% OR " +
           "a.location LIKE %:keyword%) " +
           "ORDER BY a.sortOrder DESC, a.id ASC")
    List<Attraction> searchByKeyword(@Param("keyword") String keyword, @Param("status") Attraction.AttractionStatus status);
    
    /**
     * 获取热门景点（按浏览量排序）
     */
    List<Attraction> findTop10ByStatusOrderByViewCountDescIdAsc(Attraction.AttractionStatus status);
    
    /**
     * 获取高评分景点
     */
    List<Attraction> findByRatingGreaterThanEqualAndStatusOrderByRatingDescIdAsc(BigDecimal minRating, Attraction.AttractionStatus status);
    
    /**
     * 增加浏览次数
     */
    @Modifying
    @Query("UPDATE Attraction a SET a.viewCount = a.viewCount + 1 WHERE a.id = :id")
    void incrementViewCount(@Param("id") Long id);
    
    /**
     * 根据乡镇ID统计景点数量
     */
    long countByTownIdAndStatus(Long townId, Attraction.AttractionStatus status);
    
    /**
     * 统计景点数量
     */
    long countByStatus(Attraction.AttractionStatus status);
    
    /**
     * 根据类型统计景点数量
     */
    long countByTypeAndStatus(String type, Attraction.AttractionStatus status);

    /** 统计某乡镇下的景点总数（不限状态，用于删除乡镇前的引用检查） */
    long countByTownId(Long townId);
}
