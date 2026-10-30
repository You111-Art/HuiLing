package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.entity.*;
import com.feibaodian.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 家政服务管理 Admin CRUD
 * /admin/housekeeping/**
 */
@Slf4j
@RestController
@RequestMapping("/admin/housekeeping")
@RequiredArgsConstructor
public class AdminHousekeepingController {

    private final HousekeepingCompanyRepository companyRepository;
    private final HousekeepingCategoryRepository categoryRepository;
    private final HousekeepingStaffRepository staffRepository;
    private final HousekeepingBookingRepository bookingRepository;

    // ==================== Company ====================

    @GetMapping("/companies")
    public ApiResponse<Page<HousekeepingCompany>> listCompanies(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<HousekeepingCompany> result = companyRepository.adminSearch(keyword, status, pageable);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询家政公司列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/companies")
    public ApiResponse<HousekeepingCompany> createCompany(@RequestBody HousekeepingCompany company) {
        try {
            return ApiResponse.success("创建成功", companyRepository.save(company));
        } catch (Exception e) {
            log.error("创建家政公司失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/companies/{id}")
    public ApiResponse<HousekeepingCompany> updateCompany(@PathVariable Long id, @RequestBody HousekeepingCompany body) {
        try {
            HousekeepingCompany company = companyRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("公司不存在"));
            if (body.getName() != null) company.setName(body.getName());
            if (body.getContactPerson() != null) company.setContactPerson(body.getContactPerson());
            if (body.getPhone() != null) company.setPhone(body.getPhone());
            if (body.getAddress() != null) company.setAddress(body.getAddress());
            if (body.getDescription() != null) company.setDescription(body.getDescription());
            if (body.getStatus() != null) company.setStatus(body.getStatus());
            if (body.getVerified() != null) company.setVerified(body.getVerified());
            if (body.getHourlyRate() != null) company.setHourlyRate(body.getHourlyRate());
            return ApiResponse.success("更新成功", companyRepository.save(company));
        } catch (Exception e) {
            log.error("更新家政公司失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/companies/{id}")
    public ApiResponse<Void> deleteCompany(@PathVariable Long id) {
        try {
            companyRepository.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除家政公司失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== Category ====================

    /** 管理员查询全量分类（含禁用） */
    @GetMapping("/categories")
    public ApiResponse<List<HousekeepingCategory>> listAllCategories() {
        try {
            return ApiResponse.success(categoryRepository.findAll(
                    Sort.by(Sort.Direction.DESC, "sortOrder")));
        } catch (Exception e) {
            log.error("查询分类列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/categories")
    public ApiResponse<HousekeepingCategory> createCategory(@RequestBody HousekeepingCategory category) {
        try {
            return ApiResponse.success("创建成功", categoryRepository.save(category));
        } catch (Exception e) {
            log.error("创建家政分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/categories/{id}")
    public ApiResponse<HousekeepingCategory> updateCategory(@PathVariable Long id, @RequestBody HousekeepingCategory body) {
        try {
            HousekeepingCategory category = categoryRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("分类不存在"));
            if (body.getName() != null) category.setName(body.getName());
            if (body.getDescription() != null) category.setDescription(body.getDescription());
            if (body.getBasePrice() != null) category.setBasePrice(body.getBasePrice());
            if (body.getUnit() != null) category.setUnit(body.getUnit());
            if (body.getSortOrder() != null) category.setSortOrder(body.getSortOrder());
            if (body.getStatus() != null) category.setStatus(body.getStatus());
            return ApiResponse.success("更新成功", categoryRepository.save(category));
        } catch (Exception e) {
            log.error("更新家政分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/categories/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        try {
            categoryRepository.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除家政分类失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== Staff ====================

    @PostMapping("/staff")
    public ApiResponse<HousekeepingStaff> createStaff(@RequestBody HousekeepingStaff staff) {
        try {
            return ApiResponse.success("创建成功", staffRepository.save(staff));
        } catch (Exception e) {
            log.error("创建家政人员失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/staff/{id}")
    public ApiResponse<HousekeepingStaff> updateStaff(@PathVariable Long id, @RequestBody HousekeepingStaff body) {
        try {
            HousekeepingStaff staff = staffRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("人员不存在"));
            if (body.getName() != null) staff.setName(body.getName());
            if (body.getPhone() != null) staff.setPhone(body.getPhone());
            if (body.getGender() != null) staff.setGender(body.getGender());
            if (body.getAge() != null) staff.setAge(body.getAge());
            if (body.getExperienceYears() != null) staff.setExperienceYears(body.getExperienceYears());
            if (body.getIntroduction() != null) staff.setIntroduction(body.getIntroduction());
            if (body.getStatus() != null) staff.setStatus(body.getStatus());
            if (body.getHourlyRate() != null) staff.setHourlyRate(body.getHourlyRate());
            if (body.getBackgroundCheck() != null) staff.setBackgroundCheck(body.getBackgroundCheck());
            return ApiResponse.success("更新成功", staffRepository.save(staff));
        } catch (Exception e) {
            log.error("更新家政人员失败: {}", e.getMessage(), e);
            return ApiResponse.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/staff/{id}")
    public ApiResponse<Void> deleteStaff(@PathVariable Long id) {
        try {
            staffRepository.deleteById(id);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除家政人员失败: {}", e.getMessage(), e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== Booking ====================

    /** 管理员全量预约列表 */
    @GetMapping("/bookings")
    public ApiResponse<Page<HousekeepingBooking>> listAllBookings(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<HousekeepingBooking> result;
            if (status != null && !status.trim().isEmpty()) {
                HousekeepingBooking.BookingStatus bookingStatus =
                        HousekeepingBooking.BookingStatus.valueOf(status.toUpperCase());
                result = bookingRepository.findByStatus(bookingStatus, pageable);
            } else {
                result = bookingRepository.findAll(pageable);
            }
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询家政预约列表失败: {}", e.getMessage(), e);
            return ApiResponse.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 管理员确认预约并分配服务人员
     * PUT /admin/housekeeping/bookings/{id}/confirm?staffId=xxx（staffId 可选）
     */
    @PutMapping("/bookings/{id}/confirm")
    public ApiResponse<HousekeepingBooking> adminConfirmBooking(
            @PathVariable Long id,
            @RequestParam(required = false) Long staffId) {
        try {
            HousekeepingBooking booking = bookingRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("预约记录不存在"));

            if (booking.getStatus() == HousekeepingBooking.BookingStatus.CANCELLED ||
                booking.getStatus() == HousekeepingBooking.BookingStatus.COMPLETED) {
                return ApiResponse.error("预约状态不正确，无法确认（当前状态：" + booking.getStatus() + "）");
            }

            booking.setStatus(HousekeepingBooking.BookingStatus.CONFIRMED);
            booking.setConfirmTime(LocalDateTime.now());

            if (staffId != null) {
                HousekeepingStaff staff = staffRepository.findById(staffId).orElse(null);
                if (staff != null) {
                    booking.setStaffId(staffId);
                    booking.setStaffName(staff.getName());
                    booking.setStaffPhone(staff.getPhone());
                }
            }

            bookingRepository.save(booking);
            log.info("管理员确认预约: id={}, staffId={}", id, staffId);
            return ApiResponse.success("确认成功", booking);
        } catch (Exception e) {
            log.error("管理员确认预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("确认失败: " + e.getMessage());
        }
    }

    /**
     * 管理员取消预约（跳过用户权限校验）
     * PUT /admin/housekeeping/bookings/{id}/cancel
     */
    @PutMapping("/bookings/{id}/cancel")
    public ApiResponse<HousekeepingBooking> adminCancelBooking(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "管理员取消") String reason) {
        try {
            HousekeepingBooking booking = bookingRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("预约记录不存在"));

            if (booking.getStatus() == HousekeepingBooking.BookingStatus.COMPLETED ||
                booking.getStatus() == HousekeepingBooking.BookingStatus.CANCELLED) {
                return ApiResponse.error("预约状态不正确，无法取消（当前状态：" + booking.getStatus() + "）");
            }

            booking.setStatus(HousekeepingBooking.BookingStatus.CANCELLED);
            booking.setCancelTime(LocalDateTime.now());
            booking.setCancelReason(reason);
            bookingRepository.save(booking);

            log.info("管理员取消预约: id={}, reason={}", id, reason);
            return ApiResponse.success("取消成功", booking);
        } catch (Exception e) {
            log.error("管理员取消预约失败: {}", e.getMessage(), e);
            return ApiResponse.error("取消失败: " + e.getMessage());
        }
    }
}
