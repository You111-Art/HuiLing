package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.ClaimMaterial;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 理赔材料DTO
 */
@Data
public class ClaimMaterialDTO {

    @NotNull(message = "材料类型不能为空")
    private ClaimMaterial.MaterialType materialType;

    @NotBlank(message = "材料URL不能为空")
    private String url;

    private String description; // 材料描述
}
