package com.feibaodian.backend.service;

import com.feibaodian.backend.entity.RecruitmentJob;
import com.feibaodian.backend.repository.RecruitmentJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecruitmentService {
    
    private final RecruitmentJobRepository jobRepository;
    
    /**
     * 获取职位列表
     */
    public Page<RecruitmentJob> getJobs(String keyword,
                                       String category,
                                       RecruitmentJob.JobType jobType,
                                       String location,
                                       RecruitmentJob.JobStatus status,
                                       Pageable pageable) {
        if (keyword != null || category != null || jobType != null || location != null || status != null) {
            return jobRepository.searchJobs(keyword, category, jobType, location, status, pageable);
        }
        return jobRepository.findAll(pageable);
    }
    
    /**
     * 获取活跃的职位
     */
    public Page<RecruitmentJob> getActiveJobs(Pageable pageable) {
        return jobRepository.findActiveJobs(LocalDateTime.now(), pageable);
    }
    
    /**
     * 根据分类获取职位
     */
    public Page<RecruitmentJob> getJobsByCategory(String category, Pageable pageable) {
        return jobRepository.findByCategory(category, pageable);
    }
    
    /**
     * 根据工作类型获取职位
     */
    public Page<RecruitmentJob> getJobsByType(RecruitmentJob.JobType jobType, Pageable pageable) {
        return jobRepository.findByJobType(jobType, pageable);
    }
    
    /**
     * 根据地点获取职位
     */
    public Page<RecruitmentJob> getJobsByLocation(String location, Pageable pageable) {
        return jobRepository.findByLocationContaining(location, pageable);
    }
    
    /**
     * 获取紧急招聘职位
     */
    public Page<RecruitmentJob> getUrgentJobs(Pageable pageable) {
        return jobRepository.findByUrgentAndStatus(true, RecruitmentJob.JobStatus.ACTIVE, pageable);
    }
    
    /**
     * 获取已认证的职位
     */
    public Page<RecruitmentJob> getVerifiedJobs(Pageable pageable) {
        return jobRepository.findByVerifiedAndStatus(true, RecruitmentJob.JobStatus.ACTIVE, pageable);
    }
    
    /**
     * 根据ID获取职位详情
     */
    @Transactional
    public Optional<RecruitmentJob> getJobById(Long id) {
        Optional<RecruitmentJob> job = jobRepository.findById(id);
        if (job.isPresent()) {
            // 增加浏览次数
            jobRepository.incrementViewCount(id);
        }
        return job;
    }
    
    /**
     * 创建职位
     */
    @Transactional
    public RecruitmentJob createJob(RecruitmentJob job) {
        job.setPublishTime(LocalDateTime.now());
        job.setStatus(RecruitmentJob.JobStatus.ACTIVE);
        job.setViewCount(0);
        job.setApplyCount(0);
        job.setUrgent(false);
        job.setVerified(false);
        
        return jobRepository.save(job);
    }
    
    /**
     * 更新职位
     */
    @Transactional
    public RecruitmentJob updateJob(Long id, RecruitmentJob updateData) {
        RecruitmentJob job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("职位不存在"));
        
        // 更新允许修改的字段
        if (updateData.getTitle() != null) {
            job.setTitle(updateData.getTitle());
        }
        if (updateData.getDescription() != null) {
            job.setDescription(updateData.getDescription());
        }
        if (updateData.getSalaryRange() != null) {
            job.setSalaryRange(updateData.getSalaryRange());
        }
        if (updateData.getLocation() != null) {
            job.setLocation(updateData.getLocation());
        }
        if (updateData.getExperience() != null) {
            job.setExperience(updateData.getExperience());
        }
        if (updateData.getEducation() != null) {
            job.setEducation(updateData.getEducation());
        }
        if (updateData.getRequirements() != null) {
            job.setRequirements(updateData.getRequirements());
        }
        if (updateData.getBenefits() != null) {
            job.setBenefits(updateData.getBenefits());
        }
        if (updateData.getContactPerson() != null) {
            job.setContactPerson(updateData.getContactPerson());
        }
        if (updateData.getContactPhone() != null) {
            job.setContactPhone(updateData.getContactPhone());
        }
        if (updateData.getContactEmail() != null) {
            job.setContactEmail(updateData.getContactEmail());
        }
        if (updateData.getExpireTime() != null) {
            job.setExpireTime(updateData.getExpireTime());
        }
        
        return jobRepository.save(job);
    }
    
    /**
     * 删除职位
     */
    @Transactional
    public void deleteJob(Long id) {
        if (!jobRepository.existsById(id)) {
            throw new RuntimeException("职位不存在");
        }
        jobRepository.deleteById(id);
    }
    
    /**
     * 暂停职位
     */
    @Transactional
    public RecruitmentJob pauseJob(Long id) {
        RecruitmentJob job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("职位不存在"));
        
        job.setStatus(RecruitmentJob.JobStatus.PAUSED);
        return jobRepository.save(job);
    }
    
    /**
     * 恢复职位
     */
    @Transactional
    public RecruitmentJob resumeJob(Long id) {
        RecruitmentJob job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("职位不存在"));
        
        job.setStatus(RecruitmentJob.JobStatus.ACTIVE);
        return jobRepository.save(job);
    }
    
    /**
     * 关闭职位
     */
    @Transactional
    public RecruitmentJob closeJob(Long id) {
        RecruitmentJob job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("职位不存在"));
        
        job.setStatus(RecruitmentJob.JobStatus.CLOSED);
        return jobRepository.save(job);
    }
    
    /**
     * 增加申请次数
     */
    @Transactional
    public void incrementApplyCount(Long id) {
        jobRepository.incrementApplyCount(id);
    }
    
    /**
     * 设置职位为紧急
     */
    @Transactional
    public RecruitmentJob setJobUrgent(Long id, boolean urgent) {
        RecruitmentJob job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("职位不存在"));
        
        job.setUrgent(urgent);
        return jobRepository.save(job);
    }
    
    /**
     * 认证职位
     */
    @Transactional
    public RecruitmentJob verifyJob(Long id, boolean verified) {
        RecruitmentJob job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("职位不存在"));
        
        job.setVerified(verified);
        return jobRepository.save(job);
    }
}
