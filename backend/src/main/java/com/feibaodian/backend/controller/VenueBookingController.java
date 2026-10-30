package com.feibaodian.backend.controller;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.dto.VenueBookingRequest;
import com.feibaodian.backend.dto.VenueBookingResponse;
import com.feibaodian.backend.entity.VenueBooking;
import com.feibaodian.backend.service.VenueBookingService;
import com.feibaodian.backend.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/venue-booking")
@RequiredArgsConstructor
@Slf4j
public class VenueBookingController {

    private final VenueBookingService venueBookingService;
    private final JwtUtil jwtUtil;

    /**
     * 从请求中获取当前用户ID（token 解析失败时返回 null）
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        String token = authHeader.substring(7);
        try {
            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            log.warn("解析 JWT 失败，userId 设为 null: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 创建预约（自动从 JWT 获取 userId）
     */
    @PostMapping("/bookings")
    public ApiResponse<VenueBookingResponse> createBooking(
            @Valid @RequestBody VenueBookingRequest request,
            HttpServletRequest httpRequest) {
        try {
            Long userId = getCurrentUserId(httpRequest);
            log.info("收到场馆预约请求: {}, userId={}", request, userId);
            VenueBooking booking = venueBookingService.createBooking(request, userId);
            VenueBookingResponse response = VenueBookingResponse.fromEntity(booking);
            return ApiResponse.success("预约成功", response);
        } catch (Exception e) {
            log.error("创建预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("预约失败: " + e.getMessage());
        }
    }

    /**
     * 根据预约编号获取预约详情
     */
    @GetMapping("/bookings/{bookingNumber}")
    public ApiResponse<VenueBookingResponse> getBookingByNumber(@PathVariable String bookingNumber) {
        try {
            VenueBooking booking = venueBookingService.getBookingByNumber(bookingNumber);
            VenueBookingResponse response = VenueBookingResponse.fromEntity(booking);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("获取预约详情失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取预约详情失败: " + e.getMessage());
        }
    }

    /**
     * 根据手机号获取预约记录
     */
    @GetMapping("/bookings")
    public ApiResponse<Page<VenueBookingResponse>> getBookingsByPhone(
            @RequestParam String phone,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<VenueBooking> bookings = venueBookingService.getBookingsByPhone(phone, pageable);
            Page<VenueBookingResponse> responses = bookings.map(VenueBookingResponse::fromEntity);
            return ApiResponse.success(responses);
        } catch (Exception e) {
            log.error("获取预约记录失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取预约记录失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前登录用户的预约记录（小程序"我的预约"使用）
     * GET /venue-booking/my-bookings
     */
    @GetMapping("/my-bookings")
    public ApiResponse<Page<VenueBookingResponse>> getMyBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest httpRequest) {
        try {
            Long userId = getCurrentUserId(httpRequest);
            if (userId == null) {
                return ApiResponse.error("请先登录");
            }
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<VenueBooking> bookings = venueBookingService.getBookingsByUserId(userId, pageable);
            Page<VenueBookingResponse> responses = bookings.map(VenueBookingResponse::fromEntity);
            return ApiResponse.success(responses);
        } catch (Exception e) {
            log.error("获取我的预约记录失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取预约记录失败: " + e.getMessage());
        }
    }

    /**
     * 获取指定场馆和日期的预约情况
     */
    @GetMapping("/bookings/venue")
    public ApiResponse<List<VenueBookingResponse>> getBookingsByVenueAndDate(
            @RequestParam String venueName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bookingDate) {
        try {
            List<VenueBooking> bookings = venueBookingService.getBookingsByVenueAndDate(venueName, bookingDate);
            List<VenueBookingResponse> responses = bookings.stream()
                    .map(VenueBookingResponse::fromEntity)
                    .collect(Collectors.toList());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            log.error("获取场馆预约情况失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取场馆预约情况失败: " + e.getMessage());
        }
    }

    /**
     * 检查时间段是否可预约
     */
    @GetMapping("/bookings/availability")
    public ApiResponse<Boolean> checkTimeSlotAvailability(
            @RequestParam String venueName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate bookingDate,
            @RequestParam String timeSlot) {
        try {
            boolean available = venueBookingService.isTimeSlotAvailable(venueName, bookingDate, timeSlot);
            return ApiResponse.success(available);
        } catch (Exception e) {
            log.error("检查时间段可用性失败: {}", e.getMessage(), e);
            return ApiResponse.error("检查时间段可用性失败: " + e.getMessage());
        }
    }

    /**
     * 取消预约
     */
    @PutMapping("/bookings/{bookingNumber}/cancel")
    public ApiResponse<VenueBookingResponse> cancelBooking(@PathVariable String bookingNumber) {
        try {
            VenueBooking booking = venueBookingService.cancelBooking(bookingNumber);
            VenueBookingResponse response = VenueBookingResponse.fromEntity(booking);
            return ApiResponse.success("预约已取消", response);
        } catch (Exception e) {
            log.error("取消预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("取消预约失败: " + e.getMessage());
        }
    }

    /**
     * 确认预约（管理员功能）
     */
    @PutMapping("/bookings/{bookingNumber}/confirm")
    public ApiResponse<VenueBookingResponse> confirmBooking(@PathVariable String bookingNumber) {
        try {
            VenueBooking booking = venueBookingService.confirmBooking(bookingNumber);
            VenueBookingResponse response = VenueBookingResponse.fromEntity(booking);
            return ApiResponse.success("预约已确认", response);
        } catch (Exception e) {
            log.error("确认预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("确认预约失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有预约记录（管理员功能）
     */
    @GetMapping("/admin/bookings")
    public ApiResponse<Page<VenueBookingResponse>> getAllBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<VenueBooking> bookings;
            
            if (status != null && !status.isEmpty()) {
                VenueBooking.BookingStatus bookingStatus = VenueBooking.BookingStatus.valueOf(status.toUpperCase());
                bookings = venueBookingService.getBookingsByStatus(bookingStatus, pageable);
            } else {
                bookings = venueBookingService.getAllBookings(pageable);
            }
            
            Page<VenueBookingResponse> responses = bookings.map(VenueBookingResponse::fromEntity);
            return ApiResponse.success(responses);
        } catch (Exception e) {
            log.error("获取所有预约记录失败: {}", e.getMessage(), e);
            return ApiResponse.error("获取所有预约记录失败: " + e.getMessage());
        }
    }
}
