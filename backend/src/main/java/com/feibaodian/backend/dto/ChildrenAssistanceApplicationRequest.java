package com.feibaodian.backend.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 儿童帮扶申请请求DTO
 */
@Data
public class ChildrenAssistanceApplicationRequest {

    @NotBlank(message = "儿童姓名不能为空")
    @Size(max = 50, message = "儿童姓名长度不能超过50个字符")
    private String childName;

    private Integer childAge;

    @NotBlank(message = "监护人姓名不能为空")
    @Size(max = 50, message = "监护人姓名长度不能超过50个字符")
    private String guardianName;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "联系电话格式不正确")
    private String guardianPhone;

    @NotBlank(message = "家庭住址不能为空")
    @Size(max = 200, message = "家庭住址长度不能超过200个字符")
    private String familyAddress;

    @NotBlank(message = "帮扶类型不能为空")
    private String programType; // 生活补贴、医疗救助、教育资助、营养改善

    @NotBlank(message = "情况描述不能为空")
    @Size(max = 2000, message = "情况描述长度不能超过2000个字符")
    private String situationDescription;
}
