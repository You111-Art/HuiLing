package com.feibaodian.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class NewsPageSettingsService {
    public record Category(String source, String label) {}
    public record Settings(boolean automatic, List<Category> categories, String bannerImage) {}
    private record Stored(String categories, String bannerImage) {}
    private static final Set<String> RESERVED = Set.of("全部", "政策速递", "政策公告", "惠民政策", "惠企政策");
    private static final Set<String> POLICY_CATEGORIES = Set.of("惠民政策", "惠企政策", "政策公告");

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public Settings getSettings() throws JsonProcessingException {
        Stored stored = jdbc.query("SELECT categories, banner_image FROM news_page_settings WHERE id = 1",
                (rs, i) -> new Stored(rs.getString(1), rs.getString(2)))
                .stream().findFirst().orElse(new Stored(null, ""));
        List<Category> categories = stored.categories() == null ? List.of()
                : json.readValue(stored.categories(), new TypeReference<List<Category>>() {}).stream()
                        .filter(c -> !RESERVED.contains(c.source().trim()) && !RESERVED.contains(c.label().trim())).toList();
        return new Settings(false, categories, stored.bannerImage());
    }

    public boolean acceptsCategory(String source, boolean policy) throws JsonProcessingException {
        if (source == null || source.isBlank()) return false;
        if (policy) return POLICY_CATEGORIES.contains(source);
        return getSettings().categories().stream().anyMatch(category -> category.source().equals(source));
    }

    public void saveSettings(Settings settings) throws JsonProcessingException {
        String banner = settings.bannerImage() == null ? "" : settings.bannerImage().trim();
        if (banner.length() > 500) throw new IllegalArgumentException("横幅图片路径过长");
        if (settings.automatic()) throw new IllegalArgumentException("请在新闻资讯中手动配置分类");
        if (settings.categories() == null) throw new IllegalArgumentException("缺少资讯分类列表");
        List<Category> categories = new ArrayList<>();
        Set<String> sources = new HashSet<>();
        Set<String> labels = new HashSet<>();
        for (Category item : settings.categories()) {
            String source = item == null || item.source() == null ? "" : item.source().trim();
            String label = item == null || item.label() == null ? "" : item.label().trim();
            if (label.isEmpty()) label = source;
            if (source.isEmpty() || source.length() > 50 || label.length() > 50)
                throw new IllegalArgumentException("请填写分类，分类及显示名称最多 50 字");
            if (RESERVED.contains(source) || RESERVED.contains(label))
                throw new IllegalArgumentException("资讯分类和显示名称不能使用“全部”或政策专属分类");
            if (!sources.add(source) || !labels.add(label))
                throw new IllegalArgumentException("资讯分类或显示名称重复");
            categories.add(new Category(source, label));
        }
        jdbc.update("INSERT INTO news_page_settings (id, categories, banner_image) VALUES (1, ?, ?) " +
                "ON DUPLICATE KEY UPDATE categories = VALUES(categories), banner_image = VALUES(banner_image)",
                json.writeValueAsString(categories), banner);
    }
}
