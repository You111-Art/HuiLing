package com.feibaodian.backend.service;

import com.feibaodian.backend.dto.VenueBookingRequest;
import com.feibaodian.backend.entity.VenueBooking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface VenueBookingService {

    /**
     * 创建预约（带用户ID）
     */
    VenueBooking createBooking(VenueBookingRequest request, Long userId);

    /**
     * 创建预约（兼容旧接口，userId 为 null）
     */
    VenueBooking createBooking(VenueBookingRequest request);

    /**
     * 根据预约编号获取预约详情
     */
    VenueBooking getBookingByNumber(String bookingNumber);

    /**
     * 根据手机号获取预约记录
     */
    Page<VenueBooking> getBookingsByPhone(String phone, Pageable pageable);

    /**
     * 根据用户ID获取预约记录（小程序"我的预约"）
     */
    Page<VenueBooking> getBookingsByUserId(Long userId, Pageable pageable);

    /**
     * 获取指定场馆和日期的预约记录
     */
    List<VenueBooking> getBookingsByVenueAndDate(String venueName, LocalDate bookingDate);

    /**
     * 检查时间段是否可预约
     */
    boolean isTimeSlotAvailable(String venueName, LocalDate bookingDate, String timeSlot);

    /**
     * 取消预约
     */
    VenueBooking cancelBooking(String bookingNumber);

    /**
     * 确认预约
     */
    VenueBooking confirmBooking(String bookingNumber);

    /**
     * 获取所有预约记录（管理员用）
     */
    Page<VenueBooking> getAllBookings(Pageable pageable);

    /**
     * 根据状态获取预约记录
     */
    Page<VenueBooking> getBookingsByStatus(VenueBooking.BookingStatus status, Pageable pageable);
}
