package com.feibaodian.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feibaodian.backend.controller.admin.AdminContentController;
import com.feibaodian.backend.entity.News;
import com.feibaodian.backend.repository.NewsRepository;
import com.feibaodian.backend.service.NewsPageSettingsService;
import com.feibaodian.backend.service.NewsPageSettingsService.Category;
import com.feibaodian.backend.service.NewsPageSettingsService.Settings;
import com.feibaodian.backend.service.NewsService;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NewsPageSettingsControllerTest {
    @Test
    void newArticlesUseTheSavedCategoryAndExistingArticlesKeepTheirCategoryAfterRemoval() throws Exception {
        try (var db = DriverManager.getConnection("jdbc:h2:mem:news_categories;MODE=MySQL")) {
            var jdbc = new JdbcTemplate(new SingleConnectionDataSource(db, true));
            jdbc.execute(Files.readString(Path.of("../database/migrations/20261130_news_page_settings.sql")));
            var news = mock(NewsService.class);
            var settings = new NewsPageSettingsService(jdbc, new ObjectMapper());
            settings.saveSettings(new Settings(false, List.of(new Category("社区", "社区动态")), ""));
            var repository = mock(NewsRepository.class);
            var admin = new AdminContentController(null, news, repository, settings);
            var article = new News();
            article.setTitle("周末活动");
            when(repository.save(article)).thenReturn(article);
            assertFalse(admin.createNews(article, false).isSuccess());
            article.setCategory("社区动态");
            assertFalse(admin.createNews(article, false).isSuccess());
            verify(repository, never()).save(any());
            article.setCategory("社区");
            assertTrue(admin.createNews(article, false).isSuccess());
            settings.saveSettings(new Settings(false, List.of(), ""));
            assertFalse(admin.createNews(article, false).isSuccess());
            when(repository.findById(1L)).thenReturn(Optional.of(article));
            var edit = new AdminContentController.NewsUpdate();
            edit.setCategory("社区");
            edit.setTitle("下周活动");
            assertTrue(admin.updateNews(1L, edit, false).isSuccess());
            edit.setCategory("未配置分类");
            assertFalse(admin.updateNews(1L, edit, false).isSuccess());
            assertEquals("社区", article.getCategory());
        }
    }

    @Test
    void onlySavedCategoriesAppearEvenWhenPoliciesAreAdded() throws Exception {
        try (var db = DriverManager.getConnection("jdbc:h2:mem:news_page;MODE=MySQL")) {
            var jdbc = new JdbcTemplate(new SingleConnectionDataSource(db, true));
            jdbc.execute(Files.readString(Path.of("../database/migrations/20261130_news_page_settings.sql")));
            jdbc.update("INSERT INTO news_page_settings (id, categories, banner_image) VALUES (1, NULL, 'news/old.jpg')");
            var settings = new NewsPageSettingsService(jdbc, new ObjectMapper());
            var controller = new NewsPageSettingsController(settings);
            var defaults = controller.getSettings().getData();
            assertEquals(new Settings(false, List.of(), "news/old.jpg"), defaults);
            assertFalse(settings.acceptsCategory("教育", false));
            assertFalse(settings.acceptsCategory("全部", false));

            var custom = new Settings(false, List.of(new Category("民生", "身边事"), new Category("教育", "校园")), "news/header.jpg");
            assertTrue(controller.saveSettings(custom).isSuccess());
            assertEquals(custom, controller.getSettings().getData());
            assertTrue(settings.acceptsCategory("民生", false));
            assertFalse(settings.acceptsCategory("身边事", false));
            assertFalse(settings.acceptsCategory("新输入的分类", false));
            assertTrue(settings.acceptsCategory("政策公告", true));
            var repository = mock(NewsRepository.class);
            when(repository.save(any(News.class))).thenAnswer(call -> call.getArgument(0));
            var admin = new AdminContentController(null, mock(NewsService.class), repository, settings);
            for (String policyCategory : List.of("惠民政策", "惠企政策")) {
                var article = new News();
                article.setCategory(policyCategory);
                article.setStatus(News.NewsStatus.PUBLISHED);
                assertTrue(admin.createNews(article, true).isSuccess());
                assertEquals(custom, controller.getSettings().getData());
            }
            for (var invalid : List.of(new Category("政策公告", "公告"), new Category("新闻", "政策公告"))) {
                assertFalse(controller.saveSettings(new Settings(false, List.of(invalid), "")).isSuccess());
            }
            assertEquals(custom, controller.getSettings().getData());
            var empty = new Settings(false, List.of(), "");
            assertTrue(controller.saveSettings(empty).isSuccess());
            assertEquals(empty, controller.getSettings().getData());
            assertFalse(settings.acceptsCategory("民生", false));
            assertFalse(controller.saveSettings(new Settings(true, List.of(), "")).isSuccess());
            assertEquals(empty, controller.getSettings().getData());
        }
    }
}
