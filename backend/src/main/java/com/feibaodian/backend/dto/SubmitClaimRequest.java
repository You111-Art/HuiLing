package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.InsuranceClaim;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;

/**
 * 提交理赔请求DTO
 */
@Data
public class SubmitClaimRequest {

    @NotNull(message = "保单ID不能为空")
    private Long policyId;

    @NotNull(message = "理赔类型不能为空")
    private InsuranceClaim.ClaimType claimType;

    @NotNull(message = "事故发生日期不能为空")
    private LocalDate incidentDate;

    @NotBlank(message = "事故发生地点不能为空")
    private String incidentLocation;

    @NotBlank(message = "损失描述不能为空")
    private String lossDescription;

    @Positive(message = "预估损失金额必须大于0")
    private Double lossAmountEstimated;

    private List<ClaimMaterialDTO> materials; // 理赔材料
}
