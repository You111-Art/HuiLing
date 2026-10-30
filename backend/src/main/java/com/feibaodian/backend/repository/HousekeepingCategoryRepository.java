package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.HousekeepingCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HousekeepingCategoryRepository extends JpaRepository<HousekeepingCategory, Long> {
    
    /**
     * 根据状态查询分类列表（按排序权重排序）
     */
    List<HousekeepingCategory> findByStatusOrderBySortOrderDescIdAsc(HousekeepingCategory.CategoryStatus status);
    
    /**
     * 根据状态查询分类列表（分页）
     */
    Page<HousekeepingCategory> findByStatusOrderBySortOrderDescIdAsc(
            HousekeepingCategory.CategoryStatus status, Pageable pageable);
    
    /**
     * 根据名称查询分类
     */
    HousekeepingCategory findByNameAndStatus(String name, HousekeepingCategory.CategoryStatus status);
    
    /**
     * 查询所有激活的分类
     */
    List<HousekeepingCategory> findByStatusOrderBySortOrderDesc(HousekeepingCategory.CategoryStatus status);
}
