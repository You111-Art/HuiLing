package com.feibaodian.backend.dto;

import lombok.Data;

import java.util.List;

/**
 * 乡镇风采搜索结果响应DTO
 */
@Data
public class TownCultureSearchResponse {
    
    private List<TownResponse> towns;
    private List<AttractionResponse> attractions;
    private List<SpecialtyResponse> specialties;
    private long totalCount;
    
    public TownCultureSearchResponse() {
    }
    
    public TownCultureSearchResponse(List<TownResponse> towns, List<AttractionResponse> attractions, List<SpecialtyResponse> specialties) {
        this.towns = towns;
        this.attractions = attractions;
        this.specialties = specialties;
        this.totalCount = (towns != null ? towns.size() : 0) + 
                          (attractions != null ? attractions.size() : 0) + 
                          (specialties != null ? specialties.size() : 0);
    }
}
