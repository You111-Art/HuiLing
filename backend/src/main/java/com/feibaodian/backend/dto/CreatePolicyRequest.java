package com.feibaodian.backend.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;

/**
 * 创建保单请求DTO
 */
@Data
public class CreatePolicyRequest {

    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotBlank(message = "投保人姓名不能为空")
    private String insuredName;

    private String idCard;

    private String phone;

    private String address;

    private String farmType; // 农场类型

    private Double areaSize; // 投保面积（亩）

    private Integer livestockCount; // 牲畜数量

    private List<String> insuredItems; // 投保项目

    @NotNull(message = "保险金额不能为空")
    @Positive(message = "保险金额必须大于0")
    private Double sumAssured;

    @NotNull(message = "保险开始日期不能为空")
    private LocalDate startDate;

    @NotNull(message = "保险结束日期不能为空")
    private LocalDate endDate;
}
