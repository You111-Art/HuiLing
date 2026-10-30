package com.feibaodian.backend.dto;

import com.feibaodian.backend.entity.TownCultureBanner;
import lombok.Data;

import java.time.format.DateTimeFormatter;

/**
 * 轮播图响应DTO
 */
@Data
public class BannerResponse {
    
    private Long id;
    private String title;
    private String subtitle;
    private String image;
    private String linkType;
    private String linkTypeDesc;
    private Long targetId;
    private String externalUrl;
    private String description;
    private String backgroundColor;
    private String textColor;
    private String position;
    private String positionDesc;
    private String status;
    private String statusDesc;
    private Integer sortOrder;
    private String startTime;
    private String endTime;
    private Long clickCount;
    private String createdBy;
    private String createdAt;
    private String updatedAt;
    
    /**
     * 从实体转换为DTO
     */
    public static BannerResponse fromEntity(TownCultureBanner banner) {
        if (banner == null) {
            return null;
        }
        
        BannerResponse response = new BannerResponse();
        response.setId(banner.getId());
        response.setTitle(banner.getTitle());
        response.setSubtitle(banner.getSubtitle());
        response.setImage(banner.getImage());
        response.setLinkType(banner.getLinkType().name());
        response.setLinkTypeDesc(banner.getLinkType().getDescription());
        response.setTargetId(banner.getTargetId());
        response.setExternalUrl(banner.getExternalUrl());
        response.setDescription(banner.getDescription());
        response.setBackgroundColor(banner.getBackgroundColor());
        response.setTextColor(banner.getTextColor());
        response.setPosition(banner.getPosition().name());
        response.setPositionDesc(banner.getPosition().getDescription());
        response.setStatus(banner.getStatus().name());
        response.setStatusDesc(banner.getStatus().getDescription());
        response.setSortOrder(banner.getSortOrder());
        response.setClickCount(banner.getClickCount());
        response.setCreatedBy(banner.getCreatedBy());
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        if (banner.getStartTime() != null) {
            response.setStartTime(banner.getStartTime().format(formatter));
        }
        if (banner.getEndTime() != null) {
            response.setEndTime(banner.getEndTime().format(formatter));
        }
        
        response.setCreatedAt(banner.getCreatedAt().format(formatter));
        response.setUpdatedAt(banner.getUpdatedAt().format(formatter));
        
        return response;
    }
}
