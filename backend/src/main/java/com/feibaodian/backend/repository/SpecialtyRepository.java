package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.Specialty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 特产信息Repository
 */
@Repository
public interface SpecialtyRepository extends JpaRepository<Specialty, Long> {
    
    /**
     * 根据状态查询特产列表
     */
    List<Specialty> findByStatusOrderBySortOrderDescIdAsc(Specialty.SpecialtyStatus status);
    
    /**
     * 分页查询特产列表
     */
    Page<Specialty> findByStatusOrderBySortOrderDescIdAsc(Specialty.SpecialtyStatus status, Pageable pageable);
    
    /**
     * 根据乡镇ID查询特产
     */
    List<Specialty> findByTownIdAndStatusOrderBySortOrderDescIdAsc(Long townId, Specialty.SpecialtyStatus status);
    
    /**
     * 根据分类查询特产
     */
    List<Specialty> findByCategoryAndStatusOrderBySortOrderDescIdAsc(String category, Specialty.SpecialtyStatus status);
    
    /**
     * 根据名称模糊查询
     */
    List<Specialty> findByNameContainingAndStatusOrderBySortOrderDescIdAsc(String name, Specialty.SpecialtyStatus status);
    
    /**
     * 根据关键词搜索特产
     */
    @Query("SELECT s FROM Specialty s WHERE s.status = :status AND " +
           "(s.name LIKE %:keyword% OR " +
           "s.shortDesc LIKE %:keyword% OR " +
           "s.description LIKE %:keyword% OR " +
           "s.category LIKE %:keyword% OR " +
           "s.origin LIKE %:keyword%) " +
           "ORDER BY s.sortOrder DESC, s.id ASC")
    List<Specialty> searchByKeyword(@Param("keyword") String keyword, @Param("status") Specialty.SpecialtyStatus status);
    
    /**
     * 获取热门特产（按浏览量排序）
     */
    List<Specialty> findTop10ByStatusOrderByViewCountDescIdAsc(Specialty.SpecialtyStatus status);
    
    /**
     * 获取热销特产（按销量排序）
     */
    List<Specialty> findTop10ByStatusOrderBySalesCountDescIdAsc(Specialty.SpecialtyStatus status);
    
    /**
     * 增加浏览次数
     */
    @Modifying
    @Query("UPDATE Specialty s SET s.viewCount = s.viewCount + 1 WHERE s.id = :id")
    void incrementViewCount(@Param("id") Long id);
    
    /**
     * 增加销量
     */
    @Modifying
    @Query("UPDATE Specialty s SET s.salesCount = s.salesCount + :count WHERE s.id = :id")
    void incrementSalesCount(@Param("id") Long id, @Param("count") long count);
    
    /**
     * 根据乡镇ID统计特产数量
     */
    long countByTownIdAndStatus(Long townId, Specialty.SpecialtyStatus status);
    
    /**
     * 统计特产数量
     */
    long countByStatus(Specialty.SpecialtyStatus status);
    
    /**
     * 根据分类统计特产数量
     */
    long countByCategoryAndStatus(String category, Specialty.SpecialtyStatus status);

    /** 统计某乡镇下的特产总数（不限状态，用于删除乡镇前的引用检查） */
    long countByTownId(Long townId);
}
