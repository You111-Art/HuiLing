package com.feibaodian.backend.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;
import java.time.LocalDate;

@Data
public class VenueBookingRequest {

    @NotBlank(message = "场馆名称不能为空")
    private String venueName;

    @NotNull(message = "预约日期不能为空")
    private LocalDate bookingDate;

    @NotBlank(message = "时间段不能为空")
    private String timeSlot;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Positive(message = "预约人数必须大于0")
    private Integer peopleCount = 1;

    private String purpose;
}
