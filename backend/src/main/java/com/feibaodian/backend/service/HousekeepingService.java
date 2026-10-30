package com.feibaodian.backend.service;

import com.feibaodian.backend.dto.HousekeepingBookingRequest;
import com.feibaodian.backend.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HousekeepingService {
    
    // ==================== 家政公司相关 ====================
    
    /**
     * 获取家政公司列表
     */
    Page<HousekeepingCompany> getCompanies(String keyword, 
                                          HousekeepingCompany.CompanyStatus status,
                                          Pageable pageable);
    
    /**
     * 根据ID获取公司详情
     */
    Optional<HousekeepingCompany> getCompanyById(Long id);
    
    /**
     * 根据服务类型获取公司列表
     */
    Page<HousekeepingCompany> getCompaniesByServiceType(String serviceType, Pageable pageable);
    
    /**
     * 获取推荐公司列表
     */
    Page<HousekeepingCompany> getRecommendedCompanies(BigDecimal minRating, Pageable pageable);
    
    /**
     * 获取热门公司列表
     */
    Page<HousekeepingCompany> getPopularCompanies(Pageable pageable);
    
    /**
     * 获取附近的公司
     */
    List<HousekeepingCompany> getNearbyCompanies(Double latitude, Double longitude, Double radius);
    
    /**
     * 获取已认证的公司
     */
    Page<HousekeepingCompany> getVerifiedCompanies(Pageable pageable);
    
    // ==================== 服务分类相关 ====================
    
    /**
     * 获取服务分类列表
     */
    List<HousekeepingCategory> getCategories();
    
    /**
     * 根据ID获取分类详情
     */
    Optional<HousekeepingCategory> getCategoryById(Long id);
    
    // ==================== 服务人员相关 ====================
    
    /**
     * 获取服务人员列表
     */
    Page<HousekeepingStaff> getStaff(Long companyId, 
                                    String keyword,
                                    HousekeepingStaff.Gender gender,
                                    BigDecimal minRating,
                                    Pageable pageable);
    
    /**
     * 根据ID获取服务人员详情
     */
    Optional<HousekeepingStaff> getStaffById(Long id);
    
    /**
     * 根据专业技能搜索服务人员
     */
    Page<HousekeepingStaff> getStaffBySpecialty(String specialty, Pageable pageable);
    
    /**
     * 获取公司的顶级服务人员
     */
    List<HousekeepingStaff> getTopStaffByCompany(Long companyId, int limit);
    
    /**
     * 获取热门服务人员
     */
    Page<HousekeepingStaff> getPopularStaff(Pageable pageable);
    
    // ==================== 预约相关 ====================
    
    /**
     * 创建预约
     */
    HousekeepingBooking createBooking(Long userId, HousekeepingBookingRequest request);
    
    /**
     * 获取用户的预约记录
     */
    Page<HousekeepingBooking> getUserBookings(Long userId, 
                                             HousekeepingBooking.BookingStatus status,
                                             Pageable pageable);
    
    /**
     * 根据ID获取预约详情
     */
    Optional<HousekeepingBooking> getBookingById(Long id);
    
    /**
     * 根据预约编号获取预约详情
     */
    Optional<HousekeepingBooking> getBookingByNo(String bookingNo);
    
    /**
     * 确认预约
     */
    HousekeepingBooking confirmBooking(Long bookingId, Long staffId, String staffName, String staffPhone);
    
    /**
     * 取消预约
     */
    HousekeepingBooking cancelBooking(Long bookingId, Long userId, String reason);
    
    /**
     * 开始服务
     */
    HousekeepingBooking startService(Long bookingId, Long staffId);
    
    /**
     * 完成服务
     */
    HousekeepingBooking completeService(Long bookingId, Long staffId, BigDecimal actualPrice);
    
    /**
     * 评价服务
     */
    HousekeepingBooking rateService(Long bookingId, Long userId, BigDecimal rating, String feedback);
    
    /**
     * 获取公司的预约记录
     */
    Page<HousekeepingBooking> getCompanyBookings(Long companyId, 
                                                HousekeepingBooking.BookingStatus status,
                                                Pageable pageable);
    
    /**
     * 获取服务人员的预约记录
     */
    Page<HousekeepingBooking> getStaffBookings(Long staffId, Pageable pageable);
    
    /**
     * 获取今日预约
     */
    List<HousekeepingBooking> getTodayBookings();
    
    /**
     * 获取即将开始的预约
     */
    List<HousekeepingBooking> getUpcomingBookings();
    
    /**
     * 检查预约时间冲突
     */
    boolean checkBookingConflict(Long userId, LocalDate serviceDate, String startTime, String endTime);
    
    /**
     * 获取待确认的预约
     */
    Page<HousekeepingBooking> getPendingBookings(Pageable pageable);
    
    /**
     * 获取需要评价的预约
     */
    Page<HousekeepingBooking> getBookingsNeedReview(Long userId, Pageable pageable);
    
    // ==================== 统计相关 ====================
    
    /**
     * 统计用户预约次数
     */
    long countUserBookings(Long userId, HousekeepingBooking.BookingStatus status);
    
    /**
     * 统计公司预约次数
     */
    long countCompanyBookings(Long companyId, HousekeepingBooking.BookingStatus status);
    
    /**
     * 统计公司月度预约量
     */
    long countMonthlyBookings(Long companyId, int year, int month);
    
    /**
     * 统计服务人员数量
     */
    long countStaff(Long companyId, HousekeepingStaff.StaffStatus status);
    
    /**
     * 统计公司总数
     */
    long countCompanies(HousekeepingCompany.CompanyStatus status);
}