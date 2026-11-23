package com.feibaodian.backend.repository;

import com.feibaodian.backend.entity.VenueBooking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VenueBookingRepository extends JpaRepository<VenueBooking, Long> {

    /**
     * 根据预约编号查找预约
     */
    Optional<VenueBooking> findByBookingNumber(String bookingNumber);

    /**
     * 根据手机号查找预约记录
     */
    Page<VenueBooking> findByPhoneOrderByCreatedAtDesc(String phone, Pageable pageable);

    /**
     * 根据场馆名称和日期查找预约记录
     */
    List<VenueBooking> findByVenueNameAndBookingDateOrderByTimeSlot(String venueName, LocalDate bookingDate);

    /**
     * 检查指定时间段是否已被预约
     */
    @Query("SELECT COUNT(vb) FROM VenueBooking vb WHERE vb.venueName = :venueName " +
           "AND vb.bookingDate = :bookingDate AND vb.timeSlot = :timeSlot " +
           "AND vb.status IN ('PENDING', 'CONFIRMED')")
    long countByVenueNameAndBookingDateAndTimeSlot(@Param("venueName") String venueName,
                                                   @Param("bookingDate") LocalDate bookingDate,
                                                   @Param("timeSlot") String timeSlot);

    /**
     * 根据状态查找预约记录
     */
    Page<VenueBooking> findByStatusOrderByCreatedAtDesc(VenueBooking.BookingStatus status, Pageable pageable);

    long countByStatus(VenueBooking.BookingStatus status);

    /**
     * 根据场馆名称查找预约记录
     */
    Page<VenueBooking> findByVenueNameOrderByCreatedAtDesc(String venueName, Pageable pageable);

    /**
     * 根据用户ID查找预约记录（小程序"我的预约"使用）
     */
    Page<VenueBooking> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * 根据用户ID和状态查找预约记录
     */
    Page<VenueBooking> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, VenueBooking.BookingStatus status, Pageable pageable);
}
