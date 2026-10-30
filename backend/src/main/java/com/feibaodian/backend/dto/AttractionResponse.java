package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.Attraction;
import lombok.Data;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 景点信息响应DTO
 */
@Data
public class AttractionResponse {
    
    private Long id;
    private Long townId;
    private String townName;
    private String name;
    private String shortDesc;
    private String description;
    private String image;
    private List<String> images;
    private String location;
    private String coordinates;
    private String type;
    private BigDecimal rating;
    private String openTime;
    private String ticket;
    private List<String> features;
    private String bestSeason;
    private List<String> facilities;
    private String contactPhone;
    private String website;
    private String status;
    private String statusDesc;
    private Integer sortOrder;
    private Long viewCount;
    private String createdAt;
    private String updatedAt;
    
    /**
     * 从实体转换为DTO
     */
    public static AttractionResponse fromEntity(Attraction attraction) {
        if (attraction == null) {
            return null;
        }
        
        AttractionResponse response = new AttractionResponse();
        response.setId(attraction.getId());
        response.setTownId(attraction.getTownId());
        response.setName(attraction.getName());
        response.setShortDesc(attraction.getShortDesc());
        response.setDescription(attraction.getDescription());
        response.setImage(attraction.getImage());
        response.setImages(attraction.getImages());
        response.setLocation(attraction.getLocation());
        response.setCoordinates(attraction.getCoordinates());
        response.setType(attraction.getType());
        response.setRating(attraction.getRating());
        response.setOpenTime(attraction.getOpenTime());
        response.setTicket(attraction.getTicket());
        response.setFeatures(attraction.getFeatures());
        response.setBestSeason(attraction.getBestSeason());
        response.setFacilities(attraction.getFacilities());
        response.setContactPhone(attraction.getContactPhone());
        response.setWebsite(attraction.getWebsite());
        response.setStatus(attraction.getStatus().name());
        response.setStatusDesc(attraction.getStatus().getDescription());
        response.setSortOrder(attraction.getSortOrder());
        response.setViewCount(attraction.getViewCount());
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        response.setCreatedAt(attraction.getCreatedAt().format(formatter));
        response.setUpdatedAt(attraction.getUpdatedAt().format(formatter));
        
        return response;
    }
}
