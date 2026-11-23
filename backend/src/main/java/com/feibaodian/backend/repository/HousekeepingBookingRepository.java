package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.HousekeepingBooking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HousekeepingBookingRepository extends JpaRepository<HousekeepingBooking, Long> {
    
    /**
     * 根据预约编号查询
     */
    Optional<HousekeepingBooking> findByBookingNo(String bookingNo);
    
    /**
     * 根据用户ID查询预约记录
     */
    Page<HousekeepingBooking> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    /**
     * 根据用户ID和状态查询预约记录
     */
    Page<HousekeepingBooking> findByUserIdAndStatusOrderByCreatedAtDesc(
            Long userId, HousekeepingBooking.BookingStatus status, Pageable pageable);
    
    /**
     * 根据公司ID查询预约记录
     */
    Page<HousekeepingBooking> findByCompanyIdOrderByCreatedAtDesc(Long companyId, Pageable pageable);
    
    /**
     * 根据公司ID和状态查询预约记录
     */
    Page<HousekeepingBooking> findByCompanyIdAndStatusOrderByCreatedAtDesc(
            Long companyId, HousekeepingBooking.BookingStatus status, Pageable pageable);
    
    /**
     * 根据服务人员ID查询预约记录
     */
    Page<HousekeepingBooking> findByStaffIdOrderByCreatedAtDesc(Long staffId, Pageable pageable);
    
    /**
     * 根据服务日期查询预约记录
     */
    List<HousekeepingBooking> findByServiceDateAndStatusInOrderByServiceTime(
            LocalDate serviceDate, List<HousekeepingBooking.BookingStatus> statuses);
    
    /**
     * 根据日期范围查询预约记录
     */
    @Query("SELECT b FROM HousekeepingBooking b WHERE " +
           "b.serviceDate BETWEEN :startDate AND :endDate " +
           "AND (:status IS NULL OR b.status = :status) " +
           "ORDER BY b.serviceDate DESC, b.serviceTime DESC")
    Page<HousekeepingBooking> findByDateRangeAndStatus(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") HousekeepingBooking.BookingStatus status,
            Pageable pageable);
    
    /**
     * 查询今日预约
     */
    @Query("SELECT b FROM HousekeepingBooking b WHERE " +
           "b.serviceDate = CURRENT_DATE " +
           "AND b.status IN ('CONFIRMED', 'IN_SERVICE') " +
           "ORDER BY b.serviceTime")
    List<HousekeepingBooking> findTodayBookings();
    
    /**
     * 查询即将开始的预约（今日确认状态的预约）
     */
    @Query("SELECT b FROM HousekeepingBooking b WHERE " +
           "b.status = 'CONFIRMED' " +
           "AND b.serviceDate = CURRENT_DATE " +
           "ORDER BY b.serviceTime")
    List<HousekeepingBooking> findUpcomingBookings();
    
    /**
     * 查询用户在特定日期的所有有效预约（用于冲突检查）
     */
    @Query("SELECT b FROM HousekeepingBooking b WHERE " +
           "b.userId = :userId " +
           "AND b.serviceDate = :serviceDate " +
           "AND b.status IN ('PENDING', 'CONFIRMED', 'IN_SERVICE')")
    List<HousekeepingBooking> findUserBookingsOnDate(
            @Param("userId") Long userId,
            @Param("serviceDate") LocalDate serviceDate);
    
    /**
     * 统计用户预约次数
     */
    long countByUserIdAndStatus(Long userId, HousekeepingBooking.BookingStatus status);
    
    /**
     * 统计公司预约次数
     */
    long countByCompanyIdAndStatus(Long companyId, HousekeepingBooking.BookingStatus status);
    
    /**
     * 查询待确认的预约
     */
    Page<HousekeepingBooking> findByStatusOrderByCreatedAtAsc(
            HousekeepingBooking.BookingStatus status, Pageable pageable);
    
    /**
     * 根据联系电话查询预约记录
     */
    Page<HousekeepingBooking> findByContactPhoneOrderByCreatedAtDesc(String contactPhone, Pageable pageable);
    
    /**
     * 查询需要评价的预约
     */
    @Query("SELECT b FROM HousekeepingBooking b WHERE " +
           "b.userId = :userId " +
           "AND b.status = 'COMPLETED' " +
           "AND b.rating IS NULL " +
           "ORDER BY b.endTime DESC")
    Page<HousekeepingBooking> findBookingsNeedReview(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * 统计公司月度预约量
     */
    @Query("SELECT COUNT(b) FROM HousekeepingBooking b WHERE " +
           "b.companyId = :companyId " +
           "AND b.status = 'COMPLETED' " +
           "AND FUNCTION('YEAR', b.serviceDate) = :year " +
           "AND FUNCTION('MONTH', b.serviceDate) = :month")
    long countMonthlyBookings(
            @Param("companyId") Long companyId,
            @Param("year") int year,
            @Param("month") int month);
    
    /**
     * 查询超时未确认的预约
     */
    @Query("SELECT b FROM HousekeepingBooking b WHERE " +
           "b.status = 'PENDING' " +
           "AND b.createdAt < :timeThreshold")
    List<HousekeepingBooking> findOverdueBookings(@Param("timeThreshold") LocalDateTime timeThreshold);

    /** 管理员按状态分页查询全量预约 */
    Page<HousekeepingBooking> findByStatus(HousekeepingBooking.BookingStatus status, Pageable pageable);

    long countByStatus(HousekeepingBooking.BookingStatus status);
}
