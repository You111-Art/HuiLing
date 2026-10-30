package com.feibaodian.backend.service.impl;

import com.feibaodian.backend.dto.HousekeepingBookingRequest;
import com.feibaodian.backend.entity.*;
import com.feibaodian.backend.repository.*;
import com.feibaodian.backend.service.HousekeepingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class HousekeepingServiceImpl implements HousekeepingService {
    
    private final HousekeepingCompanyRepository companyRepository;
    private final HousekeepingBookingRepository bookingRepository;
    private final HousekeepingStaffRepository staffRepository;
    private final HousekeepingCategoryRepository categoryRepository;
    
    // ==================== 家政公司相关 ====================
    
    @Override
    public Page<HousekeepingCompany> getCompanies(String keyword, 
                                                 HousekeepingCompany.CompanyStatus status,
                                                 Pageable pageable) {
        log.info("查询家政公司列表，关键词: {}, 状态: {}", keyword, status);
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            return companyRepository.searchCompanies(keyword.trim(), status, pageable);
        }
        
        if (status != null) {
            return companyRepository.findByStatus(status, pageable);
        }
        
        return companyRepository.findByStatus(
                HousekeepingCompany.CompanyStatus.ACTIVE, pageable);
    }
    
    @Override
    public Optional<HousekeepingCompany> getCompanyById(Long id) {
        log.info("查询家政公司详情，ID: {}", id);
        return companyRepository.findByIdWithDetails(id);
    }
    
    @Override
    public Page<HousekeepingCompany> getCompaniesByServiceType(String serviceType, Pageable pageable) {
        log.info("根据服务类型查询家政公司，服务类型: {}", serviceType);
        return companyRepository.findByServiceType(serviceType, 
                HousekeepingCompany.CompanyStatus.ACTIVE, pageable);
    }
    
    @Override
    public Page<HousekeepingCompany> getRecommendedCompanies(BigDecimal minRating, Pageable pageable) {
        log.info("查询推荐家政公司，最低评分: {}", minRating);
        return companyRepository.getRecommendedCompanies(
                HousekeepingCompany.CompanyStatus.ACTIVE, minRating, pageable);
    }
    
    @Override
    public Page<HousekeepingCompany> getPopularCompanies(Pageable pageable) {
        log.info("查询热门家政公司");
        return companyRepository.getPopularCompanies(
                HousekeepingCompany.CompanyStatus.ACTIVE, pageable);
    }
    
    @Override
    public List<HousekeepingCompany> getNearbyCompanies(Double latitude, Double longitude, Double radius) {
        log.info("查询附近家政公司，经纬度: ({}, {}), 半径: {}km", latitude, longitude, radius);
        return companyRepository.findNearbyCompanies(latitude, longitude, radius, 
                HousekeepingCompany.CompanyStatus.ACTIVE);
    }
    
    @Override
    public Page<HousekeepingCompany> getVerifiedCompanies(Pageable pageable) {
        log.info("查询已认证家政公司");
        return companyRepository.getVerifiedCompanies(
                HousekeepingCompany.CompanyStatus.ACTIVE, true, pageable);
    }
    
    // ==================== 服务分类相关 ====================
    
    @Override
    public List<HousekeepingCategory> getCategories() {
        log.info("查询家政服务分类列表");
        return categoryRepository.findByStatusOrderBySortOrderDescIdAsc(
                HousekeepingCategory.CategoryStatus.ACTIVE);
    }
    
    @Override
    public Optional<HousekeepingCategory> getCategoryById(Long id) {
        log.info("查询家政服务分类详情，ID: {}", id);
        return categoryRepository.findById(id);
    }
    
    // ==================== 服务人员相关 ====================
    
    @Override
    public Page<HousekeepingStaff> getStaff(Long companyId, String keyword, 
                                           HousekeepingStaff.Gender gender, BigDecimal minRating,
                                           Pageable pageable) {
        log.info("查询服务人员列表，公司ID: {}, 关键词: {}, 性别: {}, 最低评分: {}", 
                companyId, keyword, gender, minRating);
        
        return staffRepository.searchStaff(keyword, companyId, 
                HousekeepingStaff.StaffStatus.ACTIVE, gender, minRating, pageable);
    }
    
    @Override
    public Optional<HousekeepingStaff> getStaffById(Long id) {
        log.info("查询服务人员详情，ID: {}", id);
        return staffRepository.findById(id);
    }
    
    @Override
    public Page<HousekeepingStaff> getStaffBySpecialty(String specialty, Pageable pageable) {
        log.info("根据专业技能查询服务人员，技能: {}", specialty);
        return staffRepository.findBySpecialty(specialty, HousekeepingStaff.StaffStatus.ACTIVE, pageable);
    }
    
    @Override
    public List<HousekeepingStaff> getTopStaffByCompany(Long companyId, int limit) {
        log.info("查询公司顶级服务人员，公司ID: {}, 限制数量: {}", companyId, limit);
        return staffRepository.findTopStaffByCompany(companyId, PageRequest.of(0, limit));
    }
    
    @Override
    public Page<HousekeepingStaff> getPopularStaff(Pageable pageable) {
        log.info("查询热门服务人员");
        return staffRepository.findByStatusOrderByServiceCountDescRatingDesc(
                HousekeepingStaff.StaffStatus.ACTIVE, pageable);
    }
    
    // ==================== 预约相关 ====================
    
    @Override
    @Transactional
    public HousekeepingBooking createBooking(Long userId, HousekeepingBookingRequest request) {
        log.info("创建家政服务预约，用户ID: {}, 服务类型: {}", userId, request.getServiceType());
        
        // 1. 验证预约时间（不能是过去时间）
        LocalDateTime bookingDateTime = LocalDateTime.of(request.getServiceDate(), request.getServiceTime());
        if (bookingDateTime.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("预约时间不能早于当前时间");
        }
        
        // 2. 验证预约时间是否在工作时间内
        LocalTime startTime = LocalTime.of(8, 0);
        LocalTime endTime = LocalTime.of(22, 0);
        if (request.getServiceTime().isBefore(startTime) || request.getServiceTime().isAfter(endTime)) {
            throw new RuntimeException("预约时间必须在8:00-22:00之间");
        }
        
        // 3. 检查时间冲突
        String startTimeStr = request.getServiceTime().toString();
        String endTimeStr = request.getServiceTime().plusHours(request.getDuration()).toString();
        if (checkBookingConflict(userId, request.getServiceDate(), startTimeStr, endTimeStr)) {
            throw new RuntimeException("该时间段已有预约，请选择其他时间");
        }
        
        // 4. 验证公司是否存在且可用
        HousekeepingCompany company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new RuntimeException("所选公司不存在"));
        
        if (company.getStatus() != HousekeepingCompany.CompanyStatus.ACTIVE) {
            throw new RuntimeException("所选公司暂不可用");
        }
        
        // 5. 生成预约编号
        String bookingNo = generateBookingNo();
        
        // 6. 创建预约记录
        HousekeepingBooking booking = new HousekeepingBooking();
        booking.setBookingNo(bookingNo);
        booking.setUserId(userId);
        booking.setCompanyId(request.getCompanyId());
        booking.setServiceType(request.getServiceType());
        booking.setServiceDate(request.getServiceDate());
        booking.setServiceTime(request.getServiceTime());
        booking.setDuration(request.getDuration());
        booking.setContactName(request.getContactName());
        booking.setContactPhone(request.getContactPhone());
        booking.setServiceAddress(request.getServiceAddress());
        booking.setSpecialRequirements(request.getSpecialRequirements());
        booking.setServiceFee(request.getServiceFee());
        booking.setMaterialFee(request.getMaterialFee());
        booking.setTotalFee(request.getTotalFee());
        booking.setHourlyRate(request.getHourlyRate());
        booking.setServiceDescription(request.getServiceDescription());
        booking.setUrgent(request.getUrgent());
        booking.setUrgentFee(request.getUrgentFee());
        booking.setEstimatedPrice(request.getTotalFee());
        booking.setStatus(HousekeepingBooking.BookingStatus.PENDING);
        booking.setStaffId(request.getStaffId());
        
        HousekeepingBooking savedBooking = bookingRepository.save(booking);
        log.info("预约创建成功，预约号: {}", bookingNo);
        
        return savedBooking;
    }
    
    @Override
    public Page<HousekeepingBooking> getUserBookings(Long userId, 
                                                    HousekeepingBooking.BookingStatus status,
                                                    Pageable pageable) {
        log.info("查询用户预约记录，用户ID: {}, 状态: {}", userId, status);
        
        if (status != null) {
            return bookingRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, status, pageable);
        }
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }
    
    @Override
    public Optional<HousekeepingBooking> getBookingById(Long id) {
        log.info("查询预约详情，ID: {}", id);
        return bookingRepository.findById(id);
    }
    
    @Override
    public Optional<HousekeepingBooking> getBookingByNo(String bookingNo) {
        log.info("根据预约编号查询预约详情，预约号: {}", bookingNo);
        return bookingRepository.findByBookingNo(bookingNo);
    }
    
    @Override
    @Transactional
    public HousekeepingBooking confirmBooking(Long bookingId, Long staffId, String staffName, String staffPhone) {
        log.info("确认预约，预约ID: {}, 服务人员ID: {}", bookingId, staffId);
        
        HousekeepingBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));
        
        if (booking.getStatus() != HousekeepingBooking.BookingStatus.PENDING) {
            throw new RuntimeException("预约状态不正确，无法确认");
        }
        
        booking.setStatus(HousekeepingBooking.BookingStatus.CONFIRMED);
        booking.setConfirmTime(LocalDateTime.now());
        booking.setStaffId(staffId);
        booking.setStaffName(staffName);
        booking.setStaffPhone(staffPhone);
        
        return bookingRepository.save(booking);
    }
    
    @Override
    @Transactional
    public HousekeepingBooking cancelBooking(Long bookingId, Long userId, String reason) {
        log.info("取消预约，预约ID: {}, 用户ID: {}, 取消原因: {}", bookingId, userId, reason);
        
        HousekeepingBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));
        
        // 验证权限
        if (!booking.getUserId().equals(userId)) {
            throw new RuntimeException("无权限取消此预约");
        }
        
        if (booking.getStatus() == HousekeepingBooking.BookingStatus.COMPLETED ||
            booking.getStatus() == HousekeepingBooking.BookingStatus.CANCELLED) {
            throw new RuntimeException("预约状态不正确，无法取消");
        }
        
        booking.setStatus(HousekeepingBooking.BookingStatus.CANCELLED);
        booking.setCancelTime(LocalDateTime.now());
        booking.setCancelReason(reason);
        
        return bookingRepository.save(booking);
    }
    
    @Override
    @Transactional
    public HousekeepingBooking startService(Long bookingId, Long staffId) {
        log.info("开始服务，预约ID: {}, 服务人员ID: {}", bookingId, staffId);
        
        HousekeepingBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));
        
        if (booking.getStatus() != HousekeepingBooking.BookingStatus.CONFIRMED) {
            throw new RuntimeException("预约状态不正确，无法开始服务");
        }
        
        if (!booking.getStaffId().equals(staffId)) {
            throw new RuntimeException("无权限操作此预约");
        }
        
        booking.setStatus(HousekeepingBooking.BookingStatus.IN_SERVICE);
        booking.setStartTime(LocalDateTime.now());
        
        return bookingRepository.save(booking);
    }
    
    @Override
    @Transactional
    public HousekeepingBooking completeService(Long bookingId, Long staffId, BigDecimal actualPrice) {
        log.info("完成服务，预约ID: {}, 服务人员ID: {}, 实际价格: {}", bookingId, staffId, actualPrice);
        
        HousekeepingBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));
        
        if (booking.getStatus() != HousekeepingBooking.BookingStatus.IN_SERVICE) {
            throw new RuntimeException("预约状态不正确，无法完成服务");
        }
        
        if (!booking.getStaffId().equals(staffId)) {
            throw new RuntimeException("无权限操作此预约");
        }
        
        booking.setStatus(HousekeepingBooking.BookingStatus.COMPLETED);
        booking.setEndTime(LocalDateTime.now());
        booking.setActualPrice(actualPrice);
        
        return bookingRepository.save(booking);
    }
    
    @Override
    @Transactional
    public HousekeepingBooking rateService(Long bookingId, Long userId, BigDecimal rating, String feedback) {
        log.info("评价服务，预约ID: {}, 用户ID: {}, 评分: {}", bookingId, userId, rating);
        
        HousekeepingBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("预约记录不存在"));
        
        // 验证权限
        if (!booking.getUserId().equals(userId)) {
            throw new RuntimeException("无权限评价此预约");
        }
        
        if (booking.getStatus() != HousekeepingBooking.BookingStatus.COMPLETED) {
            throw new RuntimeException("预约状态不正确，无法评价");
        }
        
        if (booking.getRating() != null) {
            throw new RuntimeException("此预约已经评价过了");
        }
        
        booking.setRating(rating);
        booking.setFeedback(feedback);
        
        return bookingRepository.save(booking);
    }
    
    @Override
    public Page<HousekeepingBooking> getCompanyBookings(Long companyId, 
                                                       HousekeepingBooking.BookingStatus status,
                                                       Pageable pageable) {
        log.info("查询公司预约记录，公司ID: {}, 状态: {}", companyId, status);
        
        if (status != null) {
            return bookingRepository.findByCompanyIdAndStatusOrderByCreatedAtDesc(companyId, status, pageable);
        }
        return bookingRepository.findByCompanyIdOrderByCreatedAtDesc(companyId, pageable);
    }
    
    @Override
    public Page<HousekeepingBooking> getStaffBookings(Long staffId, Pageable pageable) {
        log.info("查询服务人员预约记录，服务人员ID: {}", staffId);
        return bookingRepository.findByStaffIdOrderByCreatedAtDesc(staffId, pageable);
    }
    
    @Override
    public List<HousekeepingBooking> getTodayBookings() {
        log.info("查询今日预约");
        return bookingRepository.findTodayBookings();
    }
    
    @Override
    public List<HousekeepingBooking> getUpcomingBookings() {
        log.info("查询即将开始的预约");
        return bookingRepository.findUpcomingBookings();
    }
    
    @Override
    public boolean checkBookingConflict(Long userId, LocalDate serviceDate, String startTime, String endTime) {
        log.info("检查预约时间冲突，用户ID: {}, 服务日期: {}, 开始时间: {}, 结束时间: {}", 
                userId, serviceDate, startTime, endTime);
        
        try {
            LocalTime newStart = LocalTime.parse(startTime);
            LocalTime newEnd = LocalTime.parse(endTime);
            
            // 获取用户在该日期的所有有效预约
            List<HousekeepingBooking> existingBookings = bookingRepository.findUserBookingsOnDate(userId, serviceDate);
            
            // 检查时间冲突
            for (HousekeepingBooking booking : existingBookings) {
                LocalTime existingStart = booking.getServiceTime();
                LocalTime existingEnd = existingStart.plusHours(booking.getDuration());
                
                // 检查时间段是否重叠
                if (!(newEnd.isBefore(existingStart) || newStart.isAfter(existingEnd) || newEnd.equals(existingStart))) {
                    log.info("发现时间冲突，现有预约: {} - {}, 新预约: {} - {}", 
                            existingStart, existingEnd, newStart, newEnd);
                    return true;
                }
            }
            
            return false;
        } catch (Exception e) {
            log.error("时间冲突检查失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public Page<HousekeepingBooking> getPendingBookings(Pageable pageable) {
        log.info("查询待确认预约");
        return bookingRepository.findByStatusOrderByCreatedAtAsc(
                HousekeepingBooking.BookingStatus.PENDING, pageable);
    }
    
    @Override
    public Page<HousekeepingBooking> getBookingsNeedReview(Long userId, Pageable pageable) {
        log.info("查询需要评价的预约，用户ID: {}", userId);
        return bookingRepository.findBookingsNeedReview(userId, pageable);
    }
    
    // ==================== 统计相关 ====================
    
    @Override
    public long countUserBookings(Long userId, HousekeepingBooking.BookingStatus status) {
        return bookingRepository.countByUserIdAndStatus(userId, status);
    }
    
    @Override
    public long countCompanyBookings(Long companyId, HousekeepingBooking.BookingStatus status) {
        return bookingRepository.countByCompanyIdAndStatus(companyId, status);
    }
    
    @Override
    public long countMonthlyBookings(Long companyId, int year, int month) {
        return bookingRepository.countMonthlyBookings(companyId, year, month);
    }
    
    @Override
    public long countStaff(Long companyId, HousekeepingStaff.StaffStatus status) {
        return staffRepository.countByCompanyIdAndStatus(companyId, status);
    }
    
    @Override
    public long countCompanies(HousekeepingCompany.CompanyStatus status) {
        return companyRepository.countByStatus(status);
    }
    
    // ==================== 私有方法 ====================
    
    private String generateBookingNo() {
        return "HK" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + 
               String.format("%03d", (int) (Math.random() * 1000));
    }
}
