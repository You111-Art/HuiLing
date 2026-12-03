package com.feibaodian.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.time.LocalDate;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InvestmentControllerTest {
    @Test
    void bannerCanBeSetReplacedAndCleared() throws Exception {
        try (var db = DriverManager.getConnection("jdbc:h2:mem:investment_banner;MODE=MySQL")) {
            var jdbc = new JdbcTemplate(new SingleConnectionDataSource(db, true));
            String migration = Files.readString(Path.of("../database/migrations/20261203_investment_page_settings.sql"));
            jdbc.execute(migration);
            var jwt = mock(JwtUtil.class);
            when(jwt.isAdminToken("token")).thenReturn(true);
            var admins = mock(AdminUserRepository.class);
            var admin = new AdminUser();
            admin.setRole(AdminUser.Role.ADMIN);
            admin.setStatus(AdminUser.Status.ACTIVE);
            when(admins.findById(1L)).thenReturn(Optional.of(admin));
            var mvc = MockMvcBuilders.standaloneSetup(new InvestmentController(jdbc, jwt, admins)).build();
            var read = get("/home/investment/page-settings");
            mvc.perform(read).andExpect(jsonPath("$.data.bannerImage").value(""));
            for (String path : java.util.List.of("investment/banner.jpg", "investment/new.webp", "")) {
                mvc.perform(put("/admin/investment/page-settings").header("Authorization", "Bearer token")
                        .requestAttr("userId", 1L).contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(new InvestmentController.PageSettings(path))))
                        .andExpect(jsonPath("$.success").value(true));
                jdbc.execute(migration);
                mvc.perform(read).andExpect(jsonPath("$.data.bannerImage").value(path));
            }
        }
    }

    @Test
    void upgradePreservesExistingArticleAndPublishedDetailsReturnOrderedBlocks() throws Exception {
        try (var db = DriverManager.getConnection("jdbc:h2:mem:investment_upgrade;MODE=MySQL;DATABASE_TO_LOWER=TRUE")) {
            var jdbc = new JdbcTemplate(new SingleConnectionDataSource(db, true));
            jdbc.execute("CREATE TABLE news(id BIGINT PRIMARY KEY)");
            jdbc.execute("CREATE TABLE investment_articles(id BIGINT PRIMARY KEY,category VARCHAR(30),title VARCHAR(200),content LONGTEXT,source VARCHAR(200),updated TIMESTAMP,publish_date DATE,original_url VARCHAR(2000),status VARCHAR(20))");
            jdbc.update("INSERT INTO investment_articles(id,category,title,content,status) VALUES (1,'招商政策','原有信息','原正文','PUBLISHED')");
            jdbc.execute(Files.readString(Path.of("../database/migrations/20261202_article_supplement.sql")));
            var controller = new InvestmentController(jdbc, null, null);
            var mapper = new ObjectMapper();
            var old = mapper.valueToTree(controller.published("", "招商政策").getData()).get(0);
            assertEquals("原正文", old.get("content").asText());
            assertEquals(0, old.get("supplement").size());
            String blocks = "[{\"type\":\"image\",\"value\":\"/images/investment/map.jpg\"},{\"type\":\"text\",\"value\":\"补充说明\"}]";
            jdbc.update("UPDATE investment_articles SET supplement=? WHERE id=1", blocks);
            var updated = mapper.valueToTree(controller.published("", "招商政策").getData()).get(0);
            assertEquals(mapper.readTree(blocks), updated.get("supplement"));
        }
    }
    @Test
    void acceptsArticleDateForCreateAndEditAndReplyPayload() throws Exception {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        JwtUtil jwt = mock(JwtUtil.class);
        AdminUserRepository admins = mock(AdminUserRepository.class);
        AdminUser admin = mock(AdminUser.class);
        when(admin.getRole()).thenReturn(AdminUser.Role.ADMIN);
        when(admin.getStatus()).thenReturn(AdminUser.Status.ACTIVE);
        when(jwt.isAdminToken("test-token")).thenReturn(true);
        when(admins.findById(1L)).thenReturn(Optional.of(admin));
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new InvestmentController(jdbc, jwt, admins))
            .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper)).build();
        String supplement = "[{\"type\":\"text\",\"value\":\"补充说明\"},{\"type\":\"image\",\"value\":\"investment/map.png\"}]";
        String article = "{\"category\":\"涉企事项\",\"title\":\"标题\",\"content\":\"正文\",\"source\":\"来源\",\"publishDate\":\"2026-11-12\",\"originalUrl\":\"https://example.com\",\"supplement\":" + supplement + "}";
        mvc.perform(post("/admin/investment/articles").header("Authorization", "Bearer test-token")
            .requestAttr("userId", 1L).contentType(MediaType.APPLICATION_JSON).content(article))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        verify(jdbc).update("INSERT INTO investment_articles(category,title,content,source,created_by,publish_date,original_url,supplement) VALUES (?,?,?,?,?,?,?,?)",
            "涉企事项", "标题", "正文", "来源", 1L, LocalDate.of(2026, 11, 12), "https://example.com", supplement);
        when(jdbc.update("UPDATE investment_articles SET category=?,title=?,content=?,source=?,publish_date=?,original_url=?,supplement=COALESCE(?,supplement),status='PENDING',reason=NULL,reviewed_by=NULL,version=version+1 WHERE id=? AND version=?",
            "涉企事项", "标题", "正文", "来源", LocalDate.of(2026, 11, 12), "https://example.com", supplement, 4L, 0L)).thenReturn(1);
        when(jdbc.update("UPDATE investment_consultations SET reply=?,status='REPLIED',replied_by=?,replied_at=CURRENT_TIMESTAMP,version=version+1 WHERE id=? AND version=?",
            "已回复", 1L, 2L, 0L)).thenReturn(1);
        mvc.perform(put("/admin/investment/articles/4?version=0").header("Authorization", "Bearer test-token")
            .requestAttr("userId", 1L).contentType(MediaType.APPLICATION_JSON).content(article))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        verify(jdbc).update("UPDATE investment_articles SET category=?,title=?,content=?,source=?,publish_date=?,original_url=?,supplement=COALESCE(?,supplement),status='PENDING',reason=NULL,reviewed_by=NULL,version=version+1 WHERE id=? AND version=?",
            "涉企事项", "标题", "正文", "来源", LocalDate.of(2026, 11, 12), "https://example.com", supplement, 4L, 0L);
        when(admin.getRole()).thenReturn(AdminUser.Role.SUPER_ADMIN);
        when(jdbc.update("UPDATE investment_articles SET category=?,title=?,content=?,source=?,publish_date=?,original_url=?,supplement=COALESCE(?,supplement),version=version+1 WHERE id=? AND version=?",
            "涉企事项", "标题", "正文", "来源", LocalDate.of(2026, 11, 12), "https://example.com", supplement, 4L, 0L)).thenReturn(1);
        mvc.perform(put("/admin/investment/articles/4?version=0").header("Authorization", "Bearer test-token")
            .requestAttr("userId", 1L).contentType(MediaType.APPLICATION_JSON).content(article))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        verify(jdbc).update("UPDATE investment_articles SET category=?,title=?,content=?,source=?,publish_date=?,original_url=?,supplement=COALESCE(?,supplement),version=version+1 WHERE id=? AND version=?",
            "涉企事项", "标题", "正文", "来源", LocalDate.of(2026, 11, 12), "https://example.com", supplement, 4L, 0L);
        mvc.perform(post("/admin/investment/consultations/2/reply").header("Authorization", "Bearer test-token")
            .requestAttr("userId", 1L).contentType(MediaType.APPLICATION_JSON).content("{\"reply\":\"已回复\",\"version\":0}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        verify(jdbc).update("INSERT INTO notifications(user_id,event_id,business_id,title,content,created_at) SELECT user_id,?,?,?,reply,CURRENT_TIMESTAMP FROM investment_consultations WHERE id=?",
            "investment-consultation-reply:2:0", "investment-consultation:2", "您的咨询已收到回复", 2L);
        when(jdbc.update("UPDATE investment_consultations SET reply=?,status='REPLIED',replied_by=?,replied_at=CURRENT_TIMESTAMP,version=version+1 WHERE id=? AND version=?",
            "已回复", 1L, 2L, 0L)).thenReturn(0);
        mvc.perform(post("/admin/investment/consultations/2/reply").header("Authorization", "Bearer test-token")
            .requestAttr("userId", 1L).contentType(MediaType.APPLICATION_JSON).content("{\"reply\":\"已回复\",\"version\":0}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(false));
        verify(jdbc, times(1)).update("INSERT INTO notifications(user_id,event_id,business_id,title,content,created_at) SELECT user_id,?,?,?,reply,CURRENT_TIMESTAMP FROM investment_consultations WHERE id=?",
            "investment-consultation-reply:2:0", "investment-consultation:2", "您的咨询已收到回复", 2L);
    }
}
