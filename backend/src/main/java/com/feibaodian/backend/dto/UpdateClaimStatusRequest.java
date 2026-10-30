package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.InsuranceClaim;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 更新理赔状态请求DTO
 */
@Data
public class UpdateClaimStatusRequest {

    @NotNull(message = "理赔状态不能为空")
    private InsuranceClaim.ClaimStatus status;

    private String auditNotes; // 审核备注

    private Double payoutAmount; // 赔付金额
}
