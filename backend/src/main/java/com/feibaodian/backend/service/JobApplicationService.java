package com.feibaodian.backend.service;

import com.feibaodian.backend.entity.JobApplication;
import com.feibaodian.backend.entity.RecruitmentJob;
import com.feibaodian.backend.repository.JobApplicationRepository;
import com.feibaodian.backend.repository.RecruitmentJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final RecruitmentJobRepository jobRepository;

    /** 简历文件存储根目录，默认 ./uploads/resumes */
    @Value("${app.upload.resume-dir:./uploads/resumes}")
    private String resumeDir;

    /** 允许的简历文件扩展名 */
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("pdf", "doc", "docx");

    /** 最大文件大小：10 MB */
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024L;

    // ==================== 投递申请 ====================

    /**
     * 提交投递申请（含简历文件上传）
     */
    @Transactional
    public JobApplication submitApplication(Long userId,
                                            Long jobId,
                                            String applicantName,
                                            String applicantPhone,
                                            String applicantEmail,
                                            String introduction,
                                            MultipartFile resumeFile) throws IOException {

        // 1. 校验职位是否存在
        RecruitmentJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("职位不存在"));

        if (job.getStatus() != RecruitmentJob.JobStatus.ACTIVE) {
            throw new RuntimeException("该职位已关闭，无法投递");
        }

        // 2. 已登录用户：检查是否重复投递
        if (userId != null && applicationRepository.existsByUserIdAndJobId(userId, jobId)) {
            throw new RuntimeException("您已投递过该职位，请勿重复投递");
        }

        // 3. 处理简历文件
        String savedFileName = null;
        String savedFilePath = null;
        long fileSize = 0;

        if (resumeFile != null && !resumeFile.isEmpty()) {
            // 校验文件大小
            if (resumeFile.getSize() > MAX_FILE_SIZE) {
                throw new RuntimeException("简历文件大小不能超过 10MB");
            }

            // 校验文件类型
            String originalName = resumeFile.getOriginalFilename();
            String ext = getExtension(originalName);
            if (!ALLOWED_EXTENSIONS.contains(ext.toLowerCase())) {
                throw new RuntimeException("简历文件格式不支持，请上传 PDF、DOC 或 DOCX 格式");
            }

            // 生成唯一文件名，避免冲突
            String uniqueName = UUID.randomUUID().toString().replace("-", "") + "." + ext;

            // 解析为绝对路径：基于 JVM 工作目录（项目根目录）
            String baseDir = System.getProperty("user.dir");
            File dir = new File(baseDir, resumeDir.startsWith("./") ? resumeDir.substring(2) : resumeDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File dest = new File(dir, uniqueName);
            resumeFile.transferTo(dest);

            savedFileName = originalName;
            savedFilePath = "resumes/" + uniqueName;
            fileSize = resumeFile.getSize();
            log.info("简历文件已保存: {}", dest.getAbsolutePath());
        }

        // 4. 生成申请编号
        String applicationNo = generateApplicationNo();

        // 5. 构建并保存申请记录
        JobApplication application = new JobApplication();
        application.setApplicationNo(applicationNo);
        application.setJobId(jobId);
        application.setJobTitle(job.getTitle());
        application.setCompany(job.getCompany());
        application.setUserId(userId);
        application.setApplicantName(applicantName);
        application.setApplicantPhone(applicantPhone);
        application.setApplicantEmail(applicantEmail);
        application.setIntroduction(introduction);
        application.setResumeFileName(savedFileName);
        application.setResumeFilePath(savedFilePath);
        application.setResumeFileSize(fileSize > 0 ? fileSize : null);
        application.setStatus(JobApplication.ApplicationStatus.PENDING);

        JobApplication saved = applicationRepository.save(application);

        // 6. 增加职位申请计数
        jobRepository.incrementApplyCount(jobId);

        log.info("投递申请已提交，申请编号: {}, 职位: {}", applicationNo, job.getTitle());
        return saved;
    }

    // ==================== 查询 ====================

    /**
     * 获取用户的投递记录列表
     */
    public Page<JobApplication> getUserApplications(Long userId, Pageable pageable) {
        return applicationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    /**
     * 根据手机号查询投递记录（未登录场景）
     */
    public Page<JobApplication> getApplicationsByPhone(String phone, Pageable pageable) {
        return applicationRepository.findByApplicantPhoneOrderByCreatedAtDesc(phone, pageable);
    }

    /**
     * 获取单条申请详情（校验归属）
     */
    public Optional<JobApplication> getApplicationById(Long id, Long userId) {
        return applicationRepository.findById(id)
                .filter(a -> userId == null || userId.equals(a.getUserId()));
    }

    /**
     * 根据申请编号查询
     */
    public Optional<JobApplication> getApplicationByNo(String applicationNo) {
        return applicationRepository.findByApplicationNo(applicationNo);
    }

    /**
     * 统计用户各状态投递数量
     * 返回 Map: { total, pending, viewed, interview, accepted, rejected }
     */
    public Map<String, Long> getUserApplicationStats(Long userId) {
        List<Object[]> rows = applicationRepository.countByUserIdGroupByStatus(userId);
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", 0L);
        stats.put("pending", 0L);
        stats.put("viewed", 0L);
        stats.put("interview", 0L);
        stats.put("accepted", 0L);
        stats.put("rejected", 0L);

        long total = 0;
        for (Object[] row : rows) {
            JobApplication.ApplicationStatus status = (JobApplication.ApplicationStatus) row[0];
            long count = (Long) row[1];
            total += count;
            stats.put(status.name().toLowerCase(), count);
        }
        stats.put("total", total);
        return stats;
    }

    // ==================== 撤回 ====================

    /**
     * 撤回投递申请
     */
    @Transactional
    public JobApplication withdrawApplication(Long id, Long userId) {
        JobApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("申请记录不存在"));

        if (!application.getUserId().equals(userId)) {
            throw new RuntimeException("无权限操作此申请");
        }

        if (application.getStatus() == JobApplication.ApplicationStatus.ACCEPTED) {
            throw new RuntimeException("已录用的申请无法撤回");
        }

        application.setStatus(JobApplication.ApplicationStatus.WITHDRAWN);
        return applicationRepository.save(application);
    }

    // ==================== 工具方法 ====================

    private String generateApplicationNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.valueOf((int) (Math.random() * 9000) + 1000);
        return "JA" + timestamp + random;
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf('.') + 1);
    }
}
