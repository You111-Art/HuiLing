package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    /** 根据申请编号查询 */
    Optional<JobApplication> findByApplicationNo(String applicationNo);

    /** 查询某用户的所有投递记录（按时间倒序） */
    Page<JobApplication> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /** 查询某用户对某职位是否已投递 */
    boolean existsByUserIdAndJobId(Long userId, Long jobId);

    /** 查询某职位的所有申请（管理端用） */
    Page<JobApplication> findByJobIdOrderByCreatedAtDesc(Long jobId, Pageable pageable);

    /** 按手机号查询（未登录用户凭手机号查自己的记录） */
    Page<JobApplication> findByApplicantPhoneOrderByCreatedAtDesc(String phone, Pageable pageable);

    /** 统计用户各状态数量 */
    @Query("SELECT a.status, COUNT(a) FROM JobApplication a WHERE a.userId = :userId GROUP BY a.status")
    java.util.List<Object[]> countByUserIdGroupByStatus(@Param("userId") Long userId);

    /** 管理员：按职位 ID 分页查询 */
    Page<JobApplication> findByJobId(Long jobId, Pageable pageable);

    /** 管理员：按状态分页查询 */
    Page<JobApplication> findByStatus(JobApplication.ApplicationStatus status, Pageable pageable);

    long countByStatus(JobApplication.ApplicationStatus status);

    /** 管理员：按职位 ID + 状态分页查询 */
    Page<JobApplication> findByJobIdAndStatus(Long jobId, JobApplication.ApplicationStatus status, Pageable pageable);
}
