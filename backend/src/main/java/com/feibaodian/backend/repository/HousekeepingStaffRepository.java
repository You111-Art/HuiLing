package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.HousekeepingStaff;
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
public interface HousekeepingStaffRepository extends JpaRepository<HousekeepingStaff, Long> {
    
    /**
     * 根据公司ID查询服务人员
     */
    Page<HousekeepingStaff> findByCompanyIdAndStatusOrderByRatingDescServiceCountDesc(
            Long companyId, HousekeepingStaff.StaffStatus status, Pageable pageable);
    
    /**
     * 根据状态查询服务人员
     */
    Page<HousekeepingStaff> findByStatusOrderByRatingDescServiceCountDesc(
            HousekeepingStaff.StaffStatus status, Pageable pageable);
    
    /**
     * 根据专业技能搜索服务人员
     */
    @Query("SELECT s FROM HousekeepingStaff s WHERE " +
           "s.status = :status " +
           "AND (:specialty IS NULL OR s.specialties LIKE %:specialty%) " +
           "ORDER BY s.rating DESC, s.serviceCount DESC")
    Page<HousekeepingStaff> findBySpecialty(
            @Param("specialty") String specialty,
            @Param("status") HousekeepingStaff.StaffStatus status,
            Pageable pageable);
    
    /**
     * 根据评分范围查询服务人员
     */
    Page<HousekeepingStaff> findByStatusAndRatingGreaterThanEqualOrderByRatingDescServiceCountDesc(
            HousekeepingStaff.StaffStatus status, BigDecimal minRating, Pageable pageable);
    
    /**
     * 根据经验年限查询服务人员
     */
    Page<HousekeepingStaff> findByStatusAndExperienceYearsGreaterThanEqualOrderByRatingDescServiceCountDesc(
            HousekeepingStaff.StaffStatus status, Integer minExperience, Pageable pageable);
    
    /**
     * 查询已通过背景调查的服务人员
     */
    Page<HousekeepingStaff> findByStatusAndBackgroundCheckOrderByRatingDescServiceCountDesc(
            HousekeepingStaff.StaffStatus status, Boolean backgroundCheck, Pageable pageable);
    
    /**
     * 根据性别查询服务人员
     */
    Page<HousekeepingStaff> findByStatusAndGenderOrderByRatingDescServiceCountDesc(
            HousekeepingStaff.StaffStatus status, HousekeepingStaff.Gender gender, Pageable pageable);
    
    /**
     * 查询公司的顶级服务人员
     */
    @Query("SELECT s FROM HousekeepingStaff s WHERE " +
           "s.companyId = :companyId " +
           "AND s.status = 'ACTIVE' " +
           "AND s.rating >= 4.5 " +
           "ORDER BY s.rating DESC, s.serviceCount DESC")
    List<HousekeepingStaff> findTopStaffByCompany(@Param("companyId") Long companyId, Pageable pageable);
    
    /**
     * 搜索服务人员
     */
    @Query("SELECT s FROM HousekeepingStaff s WHERE " +
           "(:keyword IS NULL OR s.name LIKE %:keyword% OR s.introduction LIKE %:keyword% OR s.specialties LIKE %:keyword%) " +
           "AND (:companyId IS NULL OR s.companyId = :companyId) " +
           "AND (:status IS NULL OR s.status = :status) " +
           "AND (:gender IS NULL OR s.gender = :gender) " +
           "AND (:minRating IS NULL OR s.rating >= :minRating) " +
           "ORDER BY s.rating DESC, s.serviceCount DESC")
    Page<HousekeepingStaff> searchStaff(
            @Param("keyword") String keyword,
            @Param("companyId") Long companyId,
            @Param("status") HousekeepingStaff.StaffStatus status,
            @Param("gender") HousekeepingStaff.Gender gender,
            @Param("minRating") BigDecimal minRating,
            Pageable pageable);
    
    /**
     * 统计公司服务人员数量
     */
    long countByCompanyIdAndStatus(Long companyId, HousekeepingStaff.StaffStatus status);
    
    /**
     * 根据手机号查询服务人员
     */
    Optional<HousekeepingStaff> findByPhone(String phone);
    
    /**
     * 根据身份证号查询服务人员
     */
    Optional<HousekeepingStaff> findByIdCard(String idCard);
    
    /**
     * 查询可用的服务人员（当前状态为ACTIVE）
     */
    List<HousekeepingStaff> findByCompanyIdAndStatus(Long companyId, HousekeepingStaff.StaffStatus status);
    
    /**
     * 根据年龄范围查询服务人员
     */
    @Query("SELECT s FROM HousekeepingStaff s WHERE " +
           "s.status = :status " +
           "AND (:minAge IS NULL OR s.age >= :minAge) " +
           "AND (:maxAge IS NULL OR s.age <= :maxAge) " +
           "ORDER BY s.rating DESC, s.serviceCount DESC")
    Page<HousekeepingStaff> findByAgeRange(
            @Param("minAge") Integer minAge,
            @Param("maxAge") Integer maxAge,
            @Param("status") HousekeepingStaff.StaffStatus status,
            Pageable pageable);
    
    /**
     * 查询热门服务人员（按服务次数排序）
     */
    Page<HousekeepingStaff> findByStatusOrderByServiceCountDescRatingDesc(
            HousekeepingStaff.StaffStatus status, Pageable pageable);
}
