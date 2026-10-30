package com.feibaodian.backend.service;

import com.feibaodian.backend.dto.ElderlyAppointmentRequest;
import com.feibaodian.backend.entity.ElderlyAppointment;
import com.feibaodian.backend.entity.ElderlyInstitution;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 养老服务业务接口
 */
public interface ElderlyService {
    
    /**
     * 获取养老机构列表
     */
    Page<ElderlyInstitution> getInstitutions(String keyword, String type, 
                                           ElderlyInstitution.InstitutionStatus status, 
                                           Pageable pageable);
    
    /**
     * 根据ID获取养老机构详情
     */
    Optional<ElderlyInstitution> getInstitutionById(Long id);
    
    /**
     * 获取有可用床位的机构
     */
    Page<ElderlyInstitution> getAvailableInstitutions(Pageable pageable);
    
    /**
     * 根据服务类型筛选机构
     */
    Page<ElderlyInstitution> getInstitutionsByServices(Boolean medicalServices,
                                                     Boolean rehabilitationServices,
                                                     Boolean mealServices,
                                                     Boolean entertainmentServices,
                                                     Pageable pageable);
    
    /**
     * 创建养老服务预约
     */
    ElderlyAppointment createAppointment(Long userId, ElderlyAppointmentRequest request);
    
    /**
     * 获取用户的预约记录
     */
    Page<ElderlyAppointment> getUserAppointments(Long userId, 
                                               ElderlyAppointment.AppointmentStatus status,
                                               Pageable pageable);
    
    /**
     * 根据ID获取预约详情
     */
    Optional<ElderlyAppointment> getAppointmentById(Long id);
    
    /**
     * 取消预约
     */
    ElderlyAppointment cancelAppointment(Long appointmentId, Long userId, String reason);
    
    /**
     * 确认预约（管理员操作）
     */
    ElderlyAppointment confirmAppointment(Long appointmentId, Long staffId, String staffName);
    
    /**
     * 完成预约
     */
    ElderlyAppointment completeAppointment(Long appointmentId, String feedback);
    
    /**
     * 评价预约
     */
    ElderlyAppointment rateAppointment(Long appointmentId, Long userId, BigDecimal rating, String feedback);
    
    /**
     * 获取待处理的预约
     */
    Page<ElderlyAppointment> getPendingAppointments(Pageable pageable);
    
    /**
     * 获取机构的预约记录
     */
    Page<ElderlyAppointment> getAppointmentsByInstitution(Long institutionId, 
                                                        ElderlyAppointment.AppointmentStatus status,
                                                        Pageable pageable);
    
    /**
     * 获取时间段内的预约
     */
    Page<ElderlyAppointment> getAppointmentsByDateRange(LocalDate startDate, LocalDate endDate, 
                                                      Pageable pageable);
    
    /**
     * 获取今天的预约
     */
    List<ElderlyAppointment> getTodayAppointments();
    
    /**
     * 统计预约数量
     */
    long getAppointmentCount(Long userId, ElderlyAppointment.AppointmentStatus status);
}