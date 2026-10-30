package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.HousekeepingCompany;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface HousekeepingCompanyRepository extends JpaRepository<HousekeepingCompany, Long> {
    
    /**
     * 根据状态查询公司列表
     */
    @Query("SELECT c FROM HousekeepingCompany c WHERE c.status = :status ORDER BY c.rating DESC, c.orderCount DESC")
    Page<HousekeepingCompany> getCompaniesByStatus(
            @Param("status") HousekeepingCompany.CompanyStatus status, Pageable pageable);
    
    /**
     * 简单的根据状态查询公司列表（用于测试）
     */
    Page<HousekeepingCompany> findByStatus(HousekeepingCompany.CompanyStatus status, Pageable pageable);
    
    /**
     * 根据名称搜索公司
     */
    @Query("SELECT c FROM HousekeepingCompany c WHERE " +
           "(:keyword IS NULL OR c.name LIKE %:keyword% OR c.description LIKE %:keyword%) " +
           "AND (:status IS NULL OR c.status = :status) " +
           "ORDER BY c.rating DESC, c.orderCount DESC")
    Page<HousekeepingCompany> searchCompanies(
            @Param("keyword") String keyword,
            @Param("status") HousekeepingCompany.CompanyStatus status,
            Pageable pageable);
    
    /**
     * 根据服务类型查询公司
     */
    @Query("SELECT DISTINCT c FROM HousekeepingCompany c " +
           "JOIN c.services s WHERE s.service = :serviceType " +
           "AND c.status = :status " +
           "ORDER BY c.rating DESC, c.orderCount DESC")
    Page<HousekeepingCompany> findByServiceType(
            @Param("serviceType") String serviceType,
            @Param("status") HousekeepingCompany.CompanyStatus status,
            Pageable pageable);
    
    /**
     * 根据评分范围查询公司
     */
    @Query("SELECT c FROM HousekeepingCompany c WHERE c.status = :status AND c.rating >= :minRating ORDER BY c.rating DESC, c.orderCount DESC")
    Page<HousekeepingCompany> getCompaniesByMinRating(
            @Param("status") HousekeepingCompany.CompanyStatus status, 
            @Param("minRating") BigDecimal minRating, 
            Pageable pageable);
    
    /**
     * 查询已认证的公司
     */
    @Query("SELECT c FROM HousekeepingCompany c WHERE c.status = :status AND c.verified = :verified ORDER BY c.rating DESC, c.orderCount DESC")
    Page<HousekeepingCompany> getVerifiedCompanies(
            @Param("status") HousekeepingCompany.CompanyStatus status, 
            @Param("verified") Boolean verified, 
            Pageable pageable);
    
    /**
     * 根据地理位置查询附近的公司
     */
    @Query("SELECT c FROM HousekeepingCompany c WHERE " +
           "c.status = :status " +
           "AND c.latitude IS NOT NULL AND c.longitude IS NOT NULL " +
           "AND (6371 * acos(cos(radians(:lat)) * cos(radians(c.latitude)) * " +
           "cos(radians(c.longitude) - radians(:lng)) + sin(radians(:lat)) * " +
           "sin(radians(c.latitude)))) <= :radius " +
           "ORDER BY (6371 * acos(cos(radians(:lat)) * cos(radians(c.latitude)) * " +
           "cos(radians(c.longitude) - radians(:lng)) + sin(radians(:lat)) * " +
           "sin(radians(c.latitude))))")
    List<HousekeepingCompany> findNearbyCompanies(
            @Param("lat") Double latitude,
            @Param("lng") Double longitude,
            @Param("radius") Double radius,
            @Param("status") HousekeepingCompany.CompanyStatus status);
    
    /**
     * 获取热门公司（按订单数排序）
     */
    @Query("SELECT c FROM HousekeepingCompany c WHERE c.status = :status ORDER BY c.orderCount DESC, c.rating DESC")
    Page<HousekeepingCompany> getPopularCompanies(
            @Param("status") HousekeepingCompany.CompanyStatus status, Pageable pageable);
    
    /**
     * 获取推荐公司（按评分排序）
     */
    @Query("SELECT c FROM HousekeepingCompany c WHERE c.status = :status AND c.rating > :minRating ORDER BY c.rating DESC, c.orderCount DESC")
    Page<HousekeepingCompany> getRecommendedCompanies(
            @Param("status") HousekeepingCompany.CompanyStatus status, 
            @Param("minRating") BigDecimal minRating, 
            Pageable pageable);
    
    /**
     * 根据ID查询公司详情（包含服务列表和图片）
     */
    @Query("SELECT DISTINCT c FROM HousekeepingCompany c " +
           "LEFT JOIN FETCH c.services " +
           "LEFT JOIN FETCH c.images " +
           "WHERE c.id = :id")
    Optional<HousekeepingCompany> findByIdWithDetails(@Param("id") Long id);
    
    /**
     * 统计公司总数
     */
    long countByStatus(HousekeepingCompany.CompanyStatus status);
    
    /**
     * 根据电话号码查询公司
     */
    Optional<HousekeepingCompany> findByPhone(String phone);
    
    /**
     * 根据营业执照号查询公司
     */
    Optional<HousekeepingCompany> findByLicenseNumber(String licenseNumber);

    /** 管理员分页搜索（支持关键字 + 状态字符串） */
    @Query("SELECT c FROM HousekeepingCompany c WHERE " +
           "(:keyword IS NULL OR c.name LIKE %:keyword% OR c.contactPerson LIKE %:keyword%) AND " +
           "(:status IS NULL OR CAST(c.status AS string) = :status)")
    Page<HousekeepingCompany> adminSearch(@Param("keyword") String keyword,
                                          @Param("status") String status,
                                          Pageable pageable);
}