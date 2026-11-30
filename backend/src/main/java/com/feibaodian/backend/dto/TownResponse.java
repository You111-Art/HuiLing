package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.Town;
import lombok.Data;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 乡镇信息响应DTO
 */
@Data
public class TownResponse {
    
    private Long id;
    private String name;
    private String shortDesc;
    private String description;
    private String image;
    private List<String> images;
    private BigDecimal area;
    private BigDecimal population;
    private String industry;
    private List<String> features;
    private List<String> attractions;
    private List<String> specialties;
    private String location;
    private String coordinates;
    private String contactPhone;
    private String contactAddress;
    private String status;
    private String statusDesc;
    private Integer sortOrder;
    private Long viewCount;
    private String createdAt;
    private String updatedAt;
    
    /**
     * 从实体转换为DTO
     */
    public static TownResponse fromEntity(Town town) {
        if (town == null) {
            return null;
        }
        
        TownResponse response = new TownResponse();
        response.setId(town.getId());
        response.setName(town.getName());
        response.setShortDesc(town.getShortDesc());
        response.setDescription(town.getDescription());
        response.setImage(town.getImage());
        response.setImages(town.getImages());
        response.setArea(town.getArea());
        response.setPopulation(town.getPopulation());
        response.setIndustry(town.getIndustry());
        response.setFeatures(town.getFeatures());
        response.setAttractions(town.getAttractions());
        response.setSpecialties(town.getSpecialties());
        response.setLocation(town.getLocation());
        response.setCoordinates(town.getCoordinates());
        response.setContactPhone(town.getContactPhone());
        response.setContactAddress(town.getContactAddress());
        response.setStatus(town.getStatus().name());
        response.setStatusDesc(town.getStatus().getDescription());
        response.setSortOrder(town.getSortOrder());
        response.setViewCount(town.getViewCount());
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        response.setCreatedAt(town.getCreatedAt().format(formatter));
        response.setUpdatedAt(town.getUpdatedAt().format(formatter));
        
        return response;
    }
}
