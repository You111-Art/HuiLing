package com.feibaodian.backend.service.impl;

import com.feibaodian.backend.dto.ElderlyAppointmentRequest;
import com.feibaodian.backend.entity.ElderlyAppointment;
import com.feibaodian.backend.entity.ElderlyInstitution;
import com.feibaodian.backend.repository.ElderlyAppointmentRepository;
import com.feibaodian.backend.repository.ElderlyInstitutionRepository;
import com.feibaodian.backend.service.ElderlyService;
import com.feibaodian.backend.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ElderlyServiceImpl implements ElderlyService {
    
    private final ElderlyInstitutionRepository institutionRepository;
    private final ElderlyAppointmentRepository appointmentRepository;
    
    @Override
    public Page<ElderlyInstitution> getInstitutions(String keyword, String type, 
                                                   ElderlyInstitution.InstitutionStatus status, 
                                                   Pageable pageable) {
        log.info("查询养老机构列表，关键词: {}, 类型: {}, 状态: {}", keyword, type, status);
        
        if (StringUtil.hasText(keyword) || StringUtil.hasText(type) || status != null) {
            return institutionRepository.searchInstitutions(keyword, type, status, pageable);
        }
        return institutionRepository.findAll(pageable);
    }
    
    @Override
    public Optional<ElderlyInstitution> getInstitutionById(Long id) {
        log.info("查询养老机构详情，ID: {}", id);
        return institutionRepository.findById(id);
    }
    
    @Override
    public Page<ElderlyInstitution> getAvailableInstitutions(Pageable pageable) {
        log.info("查询有可用床位的养老机构");
        return institutionRepository.findAvailableInstitutions(pageable);
    }
    
    @Override
    public Page<ElderlyInstitution> getInstitutionsByServices(Boolean medicalServices,
                                                             Boolean rehabilitationServices,
                                                             Boolean mealServices,
                                                             Boolean entertainmentServices,
                                                             Pageable pageable) {
        log.info("根据服务类型筛选机构 - 医疗: {}, 康复: {}, 餐饮: {}, 娱乐: {}", 
                medicalServices, rehabilitationServices, mealServices, entertainmentServices);
        
        return institutionRepository.findByServices(medicalServices, rehabilitationServices, 
                                                   mealServices, entertainmentServices, pageable);
    }
    
    @Override
    @Transactional
    public ElderlyAppointment createAppointment(Long userId, ElderlyAppointmentRequest request) {
        log.info("创建养老服务预约，用户ID: {}, 服务类型: {}", userId, request.getServiceType());
        
        // 1. 验证预约时间（不能是过去时间）
        LocalDateTime appointmentDateTime = LocalDateTime.of(request.getAppointmentDate(), request.getAppointmentTime());
        if (appointmentDateTime.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("预约时间不能早于当前时间");
        }
        
        // 2. 验证预约时间是否在工作时间内（8:00-18:00）
        LocalTime startTime = LocalTime.of(8, 0);
        LocalTime endTime = LocalTime.of(18, 0);
        if (request.getAppointmentTime().isBefore(startTime) || request.getAppointmentTime().isAfter(endTime)) {
            throw new RuntimeException("预约时间必须在8:00-18:00之间");
        }
        
        // 3. 检查同一时间段是否已有预约
        List<ElderlyAppointment> existingAppointments = appointmentRepository
                .findByUserIdAndAppointmentDateAndAppointmentTime(
                        userId, request.getAppointmentDate(), request.getAppointmentTime());
        
        boolean hasConflict = existingAppointments.stream()
                .anyMatch(appointment -> 
                    appointment.getStatus() == ElderlyAppointment.AppointmentStatus.PENDING ||
                    appointment.getStatus() == ElderlyAppointment.AppointmentStatus.CONFIRMED);
        
        if (hasConflict) {
            throw new RuntimeException("该时间段已有预约，请选择其他时间");
        }
        
        // 4. 验证机构是否存在且可用
        if (request.getInstitutionId() != null) {
            ElderlyInstitution institution = institutionRepository.findById(request.getInstitutionId())
                    .orElseThrow(() -> new RuntimeException("所选机构不存在"));
            
            if (institution.getStatus() != ElderlyInstitution.InstitutionStatus.AVAILABLE) {
                throw new RuntimeException("所选机构暂不可用");
            }
            
            if (institution.getAvailableBeds() <= 0) {
                throw new RuntimeException("所选机构暂无可用床位");
            }
        }
        
        // 5. 生成预约编号
        String appointmentNo = generateAppointmentNo();
        
        // 6. 创建预约记录
        ElderlyAppointment appointment = new ElderlyAppointment();
        appointment.setAppointmentNo(appointmentNo);
        appointment.setUserId(userId);
        appointment.setServiceType(request.getServiceType());
        appointment.setInstitutionId(request.getInstitutionId());
        appointment.setInstitutionName(request.getInstitutionName());
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setApplicantName(request.getApplicantName());
        appointment.setApplicantPhone(request.getApplicantPhone());
        appointment.setApplicantAddress(request.getApplicantAddress());
        appointment.setElderName(request.getElderName());
        appointment.setElderAge(request.getElderAge());
        appointment.setElderGender(request.getElderGender());
        appointment.setElderHealthStatus(request.getElderHealthStatus());
        appointment.setRemark(request.getRemark());
        appointment.setStatus(ElderlyAppointment.AppointmentStatus.PENDING);
        
        ElderlyAppointment savedAppointment = appointmentRepository.save(appointment);
        log.info("预约创建成功，预约号: {}", appointmentNo);
        
        return savedAppointment;
    }
    
    @Override
    public Page<ElderlyAppointment> getUserAppointments(Long userId, 
                                                       ElderlyAppointment.AppointmentStatus status,
                                                       Pageable pageable) {
        log.info("查询用户预约记录，用户ID: {}, 状态: {}", userId, status);
        
        if (status != null) {
            return appointmentRepository.findByUserIdAndStatus(userId, status, pageable);
        }
        return appointmentRepository.findByUserId(userId, pageable);
    }
    
    @Override
    public Optional<ElderlyAppointment> getAppointmentById(Long id) {
        log.info("查询预约详情，ID: {}", id);
        return appointmentRepository.findById(id);
    }
    
    @Override
    @Transactional
    public ElderlyAppointment cancelAppointment(Long appointmentId, Long userId, String reason) {
        log.info("取消预约，预约ID: {}, 用户ID: {}, 原因: {}", appointmentId, userId, reason);
        
        ElderlyAppointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));
        
        if (!appointment.getUserId().equals(userId)) {
            throw new RuntimeException("无权限操作此预约");
        }
        
        if (appointment.getStatus() != ElderlyAppointment.AppointmentStatus.PENDING &&
            appointment.getStatus() != ElderlyAppointment.AppointmentStatus.CONFIRMED) {
            throw new RuntimeException("当前状态不允许取消");
        }
        
        // 检查取消时间限制（预约时间前2小时内不允许取消）
        LocalDateTime appointmentDateTime = LocalDateTime.of(
                appointment.getAppointmentDate(), appointment.getAppointmentTime());
        LocalDateTime cancelDeadline = appointmentDateTime.minusHours(2);
        
        if (LocalDateTime.now().isAfter(cancelDeadline)) {
            throw new RuntimeException("预约时间前2小时内不允许取消");
        }
        
        appointment.setStatus(ElderlyAppointment.AppointmentStatus.CANCELLED);
        appointment.setCancelTime(LocalDateTime.now());
        appointment.setCancelReason(StringUtil.hasText(reason) ? reason : "用户主动取消");
        
        ElderlyAppointment savedAppointment = appointmentRepository.save(appointment);
        log.info("预约取消成功，预约号: {}", appointment.getAppointmentNo());
        
        return savedAppointment;
    }
    
    @Override
    @Transactional
    public ElderlyAppointment confirmAppointment(Long appointmentId, Long staffId, String staffName) {
        log.info("确认预约，预约ID: {}, 工作人员: {}", appointmentId, staffName);
        
        ElderlyAppointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));
        
        if (appointment.getStatus() != ElderlyAppointment.AppointmentStatus.PENDING) {
            throw new RuntimeException("当前状态不允许确认");
        }
        
        appointment.setStatus(ElderlyAppointment.AppointmentStatus.CONFIRMED);
        appointment.setConfirmTime(LocalDateTime.now());
        appointment.setStaffId(staffId);
        appointment.setStaffName(staffName);
        
        ElderlyAppointment savedAppointment = appointmentRepository.save(appointment);
        log.info("预约确认成功，预约号: {}", appointment.getAppointmentNo());
        
        return savedAppointment;
    }
    
    @Override
    @Transactional
    public ElderlyAppointment completeAppointment(Long appointmentId, String feedback) {
        log.info("完成预约，预约ID: {}", appointmentId);
        
        ElderlyAppointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));
        
        if (appointment.getStatus() != ElderlyAppointment.AppointmentStatus.CONFIRMED) {
            throw new RuntimeException("当前状态不允许完成");
        }
        
        appointment.setStatus(ElderlyAppointment.AppointmentStatus.COMPLETED);
        appointment.setCompleteTime(LocalDateTime.now());
        appointment.setFeedback(feedback);
        
        ElderlyAppointment savedAppointment = appointmentRepository.save(appointment);
        log.info("预约完成，预约号: {}", appointment.getAppointmentNo());
        
        return savedAppointment;
    }
    
    @Override
    @Transactional
    public ElderlyAppointment rateAppointment(Long appointmentId, Long userId, BigDecimal rating, String feedback) {
        log.info("评价预约，预约ID: {}, 用户ID: {}, 评分: {}", appointmentId, userId, rating);
        
        ElderlyAppointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));
        
        if (!appointment.getUserId().equals(userId)) {
            throw new RuntimeException("无权限操作此预约");
        }
        
        if (appointment.getStatus() != ElderlyAppointment.AppointmentStatus.COMPLETED) {
            throw new RuntimeException("只能对已完成的预约进行评价");
        }
        
        if (rating.compareTo(BigDecimal.ZERO) < 0 || rating.compareTo(BigDecimal.valueOf(5)) > 0) {
            throw new RuntimeException("评分必须在0-5之间");
        }
        
        appointment.setRating(rating);
        if (StringUtil.hasText(feedback)) {
            appointment.setFeedback(feedback);
        }
        
        ElderlyAppointment savedAppointment = appointmentRepository.save(appointment);
        log.info("预约评价成功，预约号: {}", appointment.getAppointmentNo());
        
        return savedAppointment;
    }
    
    @Override
    public Page<ElderlyAppointment> getPendingAppointments(Pageable pageable) {
        log.info("查询待处理的预约");
        return appointmentRepository.findPendingAppointments(pageable);
    }
    
    @Override
    public Page<ElderlyAppointment> getAppointmentsByInstitution(Long institutionId, 
                                                               ElderlyAppointment.AppointmentStatus status,
                                                               Pageable pageable) {
        log.info("查询机构预约记录，机构ID: {}, 状态: {}", institutionId, status);
        
        if (status != null) {
            return appointmentRepository.findByInstitutionIdAndStatus(institutionId, status, pageable);
        }
        return appointmentRepository.findByInstitutionId(institutionId, pageable);
    }
    
    @Override
    public Page<ElderlyAppointment> getAppointmentsByDateRange(LocalDate startDate, LocalDate endDate, 
                                                             Pageable pageable) {
        log.info("查询时间段内的预约，开始日期: {}, 结束日期: {}", startDate, endDate);
        return appointmentRepository.findByAppointmentDateBetween(startDate, endDate, pageable);
    }
    
    @Override
    public List<ElderlyAppointment> getTodayAppointments() {
        LocalDate today = LocalDate.now();
        log.info("查询今天的预约，日期: {}", today);
        return appointmentRepository.findByAppointmentDateAndStatus(today, ElderlyAppointment.AppointmentStatus.CONFIRMED);
    }
    
    @Override
    public long getAppointmentCount(Long userId, ElderlyAppointment.AppointmentStatus status) {
        if (status != null) {
            return appointmentRepository.countByUserIdAndStatus(userId, status);
        }
        return appointmentRepository.countByUserId(userId);
    }
    
    /**
     * 生成预约编号
     * 格式：YL + 年月日 + 时分秒 + 3位随机数
     */
    private String generateAppointmentNo() {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%03d", (int) (Math.random() * 1000));
        return "YL" + timestamp + random;
    }
}
