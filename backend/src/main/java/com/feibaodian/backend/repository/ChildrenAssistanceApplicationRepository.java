package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.ChildrenAssistanceApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 儿童帮扶申请Repository
 */
@Repository
public interface ChildrenAssistanceApplicationRepository extends JpaRepository<ChildrenAssistanceApplication, Long> {

    List<ChildrenAssistanceApplication.ApplicationStatus> REVIEW_STATUSES = List.of(
            ChildrenAssistanceApplication.ApplicationStatus.PENDING,
            ChildrenAssistanceApplication.ApplicationStatus.REVIEWING);

    long countByStatusIn(List<ChildrenAssistanceApplication.ApplicationStatus> statuses);

    /**
     * 根据用户ID查找申请记录
     */
    List<ChildrenAssistanceApplication> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * 根据用户ID查找申请记录（用于测试）
     */
    List<ChildrenAssistanceApplication> findByUserId(Long userId);

    /**
     * 根据用户ID分页查找申请记录
     */
    Page<ChildrenAssistanceApplication> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * 根据申请编号查找申请记录
     */
    Optional<ChildrenAssistanceApplication> findByApplicationNo(String applicationNo);

    /**
     * 根据监护人电话查找申请记录
     */
    List<ChildrenAssistanceApplication> findByGuardianPhone(String guardianPhone);

    /**
     * 根据状态查找申请记录
     */
    Page<ChildrenAssistanceApplication> findByStatusOrderByCreatedAtDesc(
            ChildrenAssistanceApplication.ApplicationStatus status, Pageable pageable);


    /**
     * 根据帮扶类型查找申请记录
     */
    Page<ChildrenAssistanceApplication> findByProgramTypeOrderByCreatedAtDesc(String programType, Pageable pageable);



    /**
     * 查找需要审核的申请
     */
    Page<ChildrenAssistanceApplication> findByStatusInOrderByCreatedAtAsc(
            List<ChildrenAssistanceApplication.ApplicationStatus> statuses, Pageable pageable);

    /**
     * 根据创建时间范围查找申请记录
     */
    @Query("SELECT a FROM ChildrenAssistanceApplication a WHERE a.createdAt BETWEEN :startTime AND :endTime " +
           "ORDER BY a.createdAt DESC")
    Page<ChildrenAssistanceApplication> findByCreatedAtBetween(
            @Param("startTime") LocalDateTime startTime, 
            @Param("endTime") LocalDateTime endTime, 
            Pageable pageable);

    /**
     * 统计各状态的申请数量
     */
    @Query("SELECT a.status, COUNT(a) FROM ChildrenAssistanceApplication a GROUP BY a.status")
    List<Object[]> countByStatus();

    /**
     * 统计各帮扶类型的申请数量
     */
    @Query("SELECT a.programType, COUNT(a) FROM ChildrenAssistanceApplication a GROUP BY a.programType")
    List<Object[]> countByProgramType();


    /**
     * 查找超期未审核的申请
     */
    @Query("SELECT a FROM ChildrenAssistanceApplication a WHERE a.status IN ('PENDING', 'REVIEWING') " +
           "AND a.createdAt < :deadline ORDER BY a.createdAt ASC")
    List<ChildrenAssistanceApplication> findOverdueApplications(@Param("deadline") LocalDateTime deadline);

    /**
     * 模糊查询申请记录
     */
    @Query("SELECT a FROM ChildrenAssistanceApplication a WHERE " +
           "a.childName LIKE %:keyword% OR " +
           "a.guardianName LIKE %:keyword% OR " +
           "a.guardianPhone LIKE %:keyword% OR " +
           "a.applicationNo LIKE %:keyword% " +
           "ORDER BY a.createdAt DESC")
    Page<ChildrenAssistanceApplication> searchApplications(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 根据用户ID和状态查找申请记录
     */
    Page<ChildrenAssistanceApplication> findByUserIdAndStatusOrderByCreatedAtDesc(
            Long userId, ChildrenAssistanceApplication.ApplicationStatus status, Pageable pageable);

    /**
     * 根据用户ID和帮扶类型查找申请记录
     */
    Page<ChildrenAssistanceApplication> findByUserIdAndProgramTypeOrderByCreatedAtDesc(
            Long userId, String programType, Pageable pageable);

    /**
     * 检查用户是否存在相同类型的有效申请
     */
    @Query("SELECT COUNT(a) > 0 FROM ChildrenAssistanceApplication a WHERE " +
           "a.userId = :userId AND a.programType = :programType " +
           "AND a.status IN ('PENDING', 'REVIEWING', 'APPROVED')")
    boolean existsActiveApplicationForUserAndProgram(@Param("userId") Long userId, @Param("programType") String programType);

    /**
     * 统计用户的申请次数
     */
    long countByUserId(Long userId);

    /**
     * 统计监护人的申请次数
     */
    long countByGuardianPhone(String guardianPhone);
}
