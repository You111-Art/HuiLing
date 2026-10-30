package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.RecruitmentJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface RecruitmentJobRepository extends JpaRepository<RecruitmentJob, Long> {
    
    /**
     * 根据职位分类查找
     */
    Page<RecruitmentJob> findByCategory(String category, Pageable pageable);
    
    /**
     * 根据工作类型查找
     */
    Page<RecruitmentJob> findByJobType(RecruitmentJob.JobType jobType, Pageable pageable);
    
    /**
     * 根据状态查找
     */
    Page<RecruitmentJob> findByStatus(RecruitmentJob.JobStatus status, Pageable pageable);
    
    /**
     * 根据地点查找
     */
    @Query("SELECT j FROM RecruitmentJob j WHERE j.location LIKE %:location%")
    Page<RecruitmentJob> findByLocationContaining(@Param("location") String location, Pageable pageable);
    
    /**
     * 根据公司名称查找
     */
    @Query("SELECT j FROM RecruitmentJob j WHERE j.company LIKE %:company%")
    Page<RecruitmentJob> findByCompanyContaining(@Param("company") String company, Pageable pageable);
    
    /**
     * 根据职位标题查找
     */
    @Query("SELECT j FROM RecruitmentJob j WHERE j.title LIKE %:title%")
    Page<RecruitmentJob> findByTitleContaining(@Param("title") String title, Pageable pageable);
    
    /**
     * 查找紧急招聘
     */
    Page<RecruitmentJob> findByUrgentAndStatus(Boolean urgent, RecruitmentJob.JobStatus status, Pageable pageable);
    
    /**
     * 查找已认证的职位
     */
    Page<RecruitmentJob> findByVerifiedAndStatus(Boolean verified, RecruitmentJob.JobStatus status, Pageable pageable);
    
    /**
     * 查找未过期的职位
     */
    @Query("SELECT j FROM RecruitmentJob j WHERE j.status = 'ACTIVE' AND (j.expireTime IS NULL OR j.expireTime > :now)")
    Page<RecruitmentJob> findActiveJobs(@Param("now") LocalDateTime now, Pageable pageable);
    
    /**
     * 综合搜索
     */
    @Query("SELECT j FROM RecruitmentJob j WHERE " +
           "(:keyword IS NULL OR j.title LIKE %:keyword% OR j.company LIKE %:keyword% OR j.description LIKE %:keyword%) AND " +
           "(:category IS NULL OR j.category = :category) AND " +
           "(:jobType IS NULL OR j.jobType = :jobType) AND " +
           "(:location IS NULL OR j.location LIKE %:location%) AND " +
           "(:status IS NULL OR j.status = :status)")
    Page<RecruitmentJob> searchJobs(@Param("keyword") String keyword,
                                   @Param("category") String category,
                                   @Param("jobType") RecruitmentJob.JobType jobType,
                                   @Param("location") String location,
                                   @Param("status") RecruitmentJob.JobStatus status,
                                   Pageable pageable);
    
    /**
     * 增加浏览次数
     */
    @Modifying
    @Query("UPDATE RecruitmentJob j SET j.viewCount = j.viewCount + 1 WHERE j.id = :id")
    void incrementViewCount(@Param("id") Long id);
    
    /**
     * 增加申请次数
     */
    @Modifying
    @Query("UPDATE RecruitmentJob j SET j.applyCount = j.applyCount + 1 WHERE j.id = :id")
    void incrementApplyCount(@Param("id") Long id);
    
    /**
     * 查找即将过期的职位
     */
    @Query("SELECT j FROM RecruitmentJob j WHERE j.status = 'ACTIVE' AND j.expireTime BETWEEN :start AND :end")
    Page<RecruitmentJob> findJobsExpiringBetween(@Param("start") LocalDateTime start,
                                                @Param("end") LocalDateTime end,
                                                Pageable pageable);
}
