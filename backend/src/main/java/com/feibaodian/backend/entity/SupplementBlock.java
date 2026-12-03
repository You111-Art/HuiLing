package com.feibaodian.backend.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;
import java.io.Serializable;
import java.util.List;

public record SupplementBlock(String type, String value) implements Serializable {
    public SupplementBlock {
        if (!("text".equals(type) || "image".equals(type)) || value == null || value.isBlank()) {
            throw new IllegalArgumentException("副文本需要文字或图片");
        }
    }

    @Converter
    public static class JsonColumn implements AttributeConverter<List<SupplementBlock>, String> {
        private static final ObjectMapper JSON = new ObjectMapper();
        private static final TypeReference<List<SupplementBlock>> BLOCKS = new TypeReference<>() {};

        @Override
        public String convertToDatabaseColumn(List<SupplementBlock> blocks) {
            if (blocks == null) return null;
            try {
                return JSON.writeValueAsString(List.copyOf(blocks));
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("无法保存副文本", e);
            }
        }

        @Override
        public List<SupplementBlock> convertToEntityAttribute(String json) {
            if (json == null) return List.of();
            try {
                return JSON.readValue(json, BLOCKS);
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("无法读取副文本", e);
            }
        }
    }
}
