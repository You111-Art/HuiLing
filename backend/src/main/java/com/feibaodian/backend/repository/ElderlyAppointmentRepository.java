package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.ElderlyAppointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ElderlyAppointmentRepository extends JpaRepository<ElderlyAppointment, Long> {
    
    /**
     * 根据用户ID查找预约记录
     */
    Page<ElderlyAppointment> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 根据用户ID和状态查找预约记录
     */
    Page<ElderlyAppointment> findByUserIdAndStatus(Long userId, ElderlyAppointment.AppointmentStatus status, Pageable pageable);
    
    /**
     * 根据机构ID查找预约记录
     */
    Page<ElderlyAppointment> findByInstitutionId(Long institutionId, Pageable pageable);
    
    /**
     * 根据状态查找预约记录
     */
    Page<ElderlyAppointment> findByStatus(ElderlyAppointment.AppointmentStatus status, Pageable pageable);

    long countByStatus(ElderlyAppointment.AppointmentStatus status);
    
    /**
     * 根据预约日期查找预约记录
     */
    Page<ElderlyAppointment> findByAppointmentDate(LocalDate appointmentDate, Pageable pageable);
    
    /**
     * 根据预约日期范围查找预约记录
     */
    @Query("SELECT a FROM ElderlyAppointment a WHERE a.appointmentDate BETWEEN :startDate AND :endDate")
    Page<ElderlyAppointment> findByAppointmentDateBetween(@Param("startDate") LocalDate startDate,
                                                         @Param("endDate") LocalDate endDate,
                                                         Pageable pageable);
    
    /**
     * 查找用户在指定日期的预约记录
     */
    @Query("SELECT a FROM ElderlyAppointment a WHERE a.userId = :userId AND a.appointmentDate = :appointmentDate")
    List<ElderlyAppointment> findByUserIdAndAppointmentDate(@Param("userId") Long userId,
                                                           @Param("appointmentDate") LocalDate appointmentDate);
    
    /**
     * 统计用户的预约次数
     */
    @Query("SELECT COUNT(a) FROM ElderlyAppointment a WHERE a.userId = :userId")
    Long countByUserId(@Param("userId") Long userId);
    
    /**
     * 统计机构的预约次数
     */
    @Query("SELECT COUNT(a) FROM ElderlyAppointment a WHERE a.institutionId = :institutionId")
    Long countByInstitutionId(@Param("institutionId") Long institutionId);
    
    /**
     * 查找待处理的预约记录
     */
    @Query("SELECT a FROM ElderlyAppointment a WHERE a.status = 'PENDING' ORDER BY a.createdAt ASC")
    Page<ElderlyAppointment> findPendingAppointments(Pageable pageable);
    
    /**
     * 根据机构ID和状态查找预约记录
     */
    Page<ElderlyAppointment> findByInstitutionIdAndStatus(Long institutionId, 
                                                         ElderlyAppointment.AppointmentStatus status, 
                                                         Pageable pageable);
    
    /**
     * 根据用户ID、预约日期和时间查找预约记录
     */
    @Query("SELECT a FROM ElderlyAppointment a WHERE a.userId = :userId AND a.appointmentDate = :appointmentDate AND a.appointmentTime = :appointmentTime")
    List<ElderlyAppointment> findByUserIdAndAppointmentDateAndAppointmentTime(@Param("userId") Long userId,
                                                                             @Param("appointmentDate") LocalDate appointmentDate,
                                                                             @Param("appointmentTime") java.time.LocalTime appointmentTime);
    
    /**
     * 根据预约日期和状态查找预约记录
     */
    List<ElderlyAppointment> findByAppointmentDateAndStatus(LocalDate appointmentDate, 
                                                          ElderlyAppointment.AppointmentStatus status);
    
    /**
     * 统计用户特定状态的预约数量
     */
    long countByUserIdAndStatus(Long userId, ElderlyAppointment.AppointmentStatus status);
    
    /**
     * 根据预约编号查找预约记录
     */
    Optional<ElderlyAppointment> findByAppointmentNo(String appointmentNo);
    
    /**
     * 查找最近的预约记录
     */
    @Query("SELECT a FROM ElderlyAppointment a WHERE a.userId = :userId AND a.appointmentDate >= CURRENT_DATE ORDER BY a.appointmentDate ASC, a.appointmentTime ASC")
    List<ElderlyAppointment> findUpcomingAppointments(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * 统计今日预约数量
     */
    @Query("SELECT COUNT(a) FROM ElderlyAppointment a WHERE DATE(a.appointmentDate) = CURRENT_DATE AND a.status IN ('PENDING', 'CONFIRMED')")
    long countTodayAppointments();
}
