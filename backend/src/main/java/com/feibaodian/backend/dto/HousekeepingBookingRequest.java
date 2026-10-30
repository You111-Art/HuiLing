package com.feibaodian.backend.dto;

import lombok.Data;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class HousekeepingBookingRequest {
    
    @NotNull(message = "公司ID不能为空")
    private Long companyId;
    
    @NotBlank(message = "服务类型不能为空")
    @Size(max = 50, message = "服务类型长度不能超过50个字符")
    private String serviceType;
    
    @NotNull(message = "服务日期不能为空")
    @Future(message = "服务日期必须是未来时间")
    private LocalDate serviceDate;
    
    @NotNull(message = "服务时间不能为空")
    private LocalTime serviceTime;
    
    @NotNull(message = "服务时长不能为空")
    @Min(value = 1, message = "服务时长至少为1小时")
    @Max(value = 24, message = "服务时长不能超过24小时")
    private Integer duration;
    
    @NotBlank(message = "联系人姓名不能为空")
    @Size(max = 50, message = "联系人姓名长度不能超过50个字符")
    private String contactName;
    
    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "联系电话格式不正确")
    private String contactPhone;
    
    @NotBlank(message = "服务地址不能为空")
    @Size(max = 200, message = "服务地址长度不能超过200个字符")
    private String serviceAddress;
    
    @Size(max = 500, message = "特殊要求长度不能超过500个字符")
    private String specialRequirements;
    
    private Long staffId; // 指定服务人员ID（可选）
    
    private Boolean urgent = false; // 是否加急服务
    
    @Size(max = 500, message = "服务描述长度不能超过500个字符")
    private String serviceDescription;
    
    // 费用相关字段（前端计算，后端验证）
    @DecimalMin(value = "0.0", message = "服务费不能为负数")
    private BigDecimal serviceFee;
    
    @DecimalMin(value = "0.0", message = "材料费不能为负数")
    private BigDecimal materialFee = BigDecimal.ZERO;
    
    @DecimalMin(value = "0.0", message = "总费用不能为负数")
    private BigDecimal totalFee;
    
    @DecimalMin(value = "0.0", message = "小时费率不能为负数")
    private BigDecimal hourlyRate;
    
    @DecimalMin(value = "0.0", message = "加急费用不能为负数")
    private BigDecimal urgentFee = BigDecimal.ZERO;
}