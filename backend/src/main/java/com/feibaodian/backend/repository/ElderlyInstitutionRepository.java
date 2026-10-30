package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.ElderlyInstitution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ElderlyInstitutionRepository extends JpaRepository<ElderlyInstitution, Long> {
    
    /**
     * 根据类型查找机构
     */
    Page<ElderlyInstitution> findByType(String type, Pageable pageable);
    
    /**
     * 根据状态查找机构
     */
    Page<ElderlyInstitution> findByStatus(ElderlyInstitution.InstitutionStatus status, Pageable pageable);
    
    /**
     * 根据名称模糊查询
     */
    @Query("SELECT e FROM ElderlyInstitution e WHERE e.name LIKE %:name%")
    Page<ElderlyInstitution> findByNameContaining(@Param("name") String name, Pageable pageable);
    
    /**
     * 根据地址模糊查询
     */
    @Query("SELECT e FROM ElderlyInstitution e WHERE e.address LIKE %:address%")
    Page<ElderlyInstitution> findByAddressContaining(@Param("address") String address, Pageable pageable);
    
    /**
     * 根据评分范围查询
     */
    @Query("SELECT e FROM ElderlyInstitution e WHERE e.rating >= :minRating AND e.rating <= :maxRating")
    Page<ElderlyInstitution> findByRatingBetween(@Param("minRating") BigDecimal minRating, 
                                                @Param("maxRating") BigDecimal maxRating, 
                                                Pageable pageable);
    
    /**
     * 查找有可用床位的机构
     */
    @Query("SELECT e FROM ElderlyInstitution e WHERE e.availableBeds > 0 AND e.status = 'AVAILABLE'")
    Page<ElderlyInstitution> findAvailableInstitutions(Pageable pageable);
    
    /**
     * 根据服务类型查询
     */
    @Query("SELECT e FROM ElderlyInstitution e WHERE " +
           "(:medicalServices = false OR e.medicalServices = :medicalServices) AND " +
           "(:rehabilitationServices = false OR e.rehabilitationServices = :rehabilitationServices) AND " +
           "(:mealServices = false OR e.mealServices = :mealServices) AND " +
           "(:entertainmentServices = false OR e.entertainmentServices = :entertainmentServices)")
    Page<ElderlyInstitution> findByServices(@Param("medicalServices") Boolean medicalServices,
                                           @Param("rehabilitationServices") Boolean rehabilitationServices,
                                           @Param("mealServices") Boolean mealServices,
                                           @Param("entertainmentServices") Boolean entertainmentServices,
                                           Pageable pageable);
    
    /**
     * 综合搜索
     */
    @Query("SELECT e FROM ElderlyInstitution e WHERE " +
           "(:keyword IS NULL OR e.name LIKE %:keyword% OR e.address LIKE %:keyword% OR e.description LIKE %:keyword%) AND " +
           "(:type IS NULL OR e.type = :type) AND " +
           "(:status IS NULL OR e.status = :status)")
    Page<ElderlyInstitution> searchInstitutions(@Param("keyword") String keyword,
                                               @Param("type") String type,
                                               @Param("status") ElderlyInstitution.InstitutionStatus status,
                                               Pageable pageable);
}
