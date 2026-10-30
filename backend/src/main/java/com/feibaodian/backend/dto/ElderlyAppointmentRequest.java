package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.ElderlyAppointment;
import lombok.Data;

import javax.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ElderlyAppointmentRequest {
    
    @NotBlank(message = "服务类型不能为空")
    private String serviceType;
    
    private Long institutionId;
    
    @NotBlank(message = "机构名称不能为空")
    private String institutionName;
    
    @NotNull(message = "预约日期不能为空")
    @Future(message = "预约日期必须是未来时间")
    private LocalDate appointmentDate;
    
    @NotNull(message = "预约时间不能为空")
    private LocalTime appointmentTime;
    
    @NotBlank(message = "申请人姓名不能为空")
    private String applicantName;
    
    @NotBlank(message = "申请人电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "申请人电话格式不正确")
    private String applicantPhone;
    
    @NotBlank(message = "申请人地址不能为空")
    private String applicantAddress;
    
    @NotBlank(message = "老人姓名不能为空")
    private String elderName;
    
    @NotNull(message = "老人年龄不能为空")
    @Min(value = 60, message = "老人年龄应在60岁以上")
    @Max(value = 120, message = "老人年龄应在120岁以下")
    private Integer elderAge;
    
    @NotNull(message = "老人性别不能为空")
    private ElderlyAppointment.Gender elderGender;
    
    @NotBlank(message = "老人健康状况不能为空")
    private String elderHealthStatus;
    
    private String remark;
}
