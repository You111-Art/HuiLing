package com.feibaodian.backend.controller.admin;

import com.feibaodian.backend.dto.ApiResponse;
import com.feibaodian.backend.dto.UpdateClaimStatusRequest;
import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.InsuranceClaimRepository;
import com.feibaodian.backend.service.AdminAccess;
import com.feibaodian.backend.service.InsuranceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
public class AdminInsuranceClaimController {
    private final AdminAccess access;
    private final InsuranceClaimRepository claims;
    private final InsuranceService insuranceService;

    @GetMapping("/admin/insurance/claims")
    public ApiResponse<Page<InsuranceClaimRepository.AdminClaimRow>> list(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "false") boolean pending,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader("Authorization") String authorization,
            @RequestAttribute("userId") Long adminId) {
        access.requireActive(authorization, adminId);
        return ApiResponse.success(claims.findForAdmin(userId, pending, InsuranceClaimRepository.REVIEW_STATUSES,
                PageRequest.of(page, Math.min(size, 100))));
    }

    @PutMapping("/admin/insurance/claims/{id}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long id,
                                          @Valid @RequestBody UpdateClaimStatusRequest update,
                                          @RequestHeader("Authorization") String authorization,
                                          @RequestAttribute("userId") Long adminId) {
        if (access.requireActive(authorization, adminId).getRole() == AdminUser.Role.READONLY) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "没有理赔审核权限");
        }
        insuranceService.adminUpdateClaimStatus(id, update);
        return ApiResponse.success(null);
    }
}
