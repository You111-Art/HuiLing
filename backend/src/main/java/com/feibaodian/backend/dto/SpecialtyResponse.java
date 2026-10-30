package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.Specialty;
import lombok.Data;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 特产信息响应DTO
 */
@Data
public class SpecialtyResponse {
    
    private Long id;
    private Long townId;
    private String townName;
    private String name;
    private String shortDesc;
    private String description;
    private String image;
    private List<String> images;
    private String origin;
    private String category;
    private String price;
    private List<String> features;
    private String season;
    private List<String> certification;
    private String nutritionalValue;
    private String storageMethod;
    private String productionProcess;
    private String contactPhone;
    private List<String> purchaseChannels;
    private String status;
    private String statusDesc;
    private Integer sortOrder;
    private Long viewCount;
    private Long salesCount;
    private String createdAt;
    private String updatedAt;
    
    /**
     * 从实体转换为DTO
     */
    public static SpecialtyResponse fromEntity(Specialty specialty) {
        if (specialty == null) {
            return null;
        }
        
        SpecialtyResponse response = new SpecialtyResponse();
        response.setId(specialty.getId());
        response.setTownId(specialty.getTownId());
        response.setName(specialty.getName());
        response.setShortDesc(specialty.getShortDesc());
        response.setDescription(specialty.getDescription());
        response.setImage(specialty.getImage());
        response.setImages(specialty.getImages());
        response.setOrigin(specialty.getOrigin());
        response.setCategory(specialty.getCategory());
        response.setPrice(specialty.getPrice());
        response.setFeatures(specialty.getFeatures());
        response.setSeason(specialty.getSeason());
        response.setCertification(specialty.getCertification());
        response.setNutritionalValue(specialty.getNutritionalValue());
        response.setStorageMethod(specialty.getStorageMethod());
        response.setProductionProcess(specialty.getProductionProcess());
        response.setContactPhone(specialty.getContactPhone());
        response.setPurchaseChannels(specialty.getPurchaseChannels());
        response.setStatus(specialty.getStatus().name());
        response.setStatusDesc(specialty.getStatus().getDescription());
        response.setSortOrder(specialty.getSortOrder());
        response.setViewCount(specialty.getViewCount());
        response.setSalesCount(specialty.getSalesCount());
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        response.setCreatedAt(specialty.getCreatedAt().format(formatter));
        response.setUpdatedAt(specialty.getUpdatedAt().format(formatter));
        
        return response;
    }
}
