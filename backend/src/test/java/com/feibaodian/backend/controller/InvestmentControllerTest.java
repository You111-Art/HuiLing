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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.time.LocalDate;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InvestmentControllerTest {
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
        String article = "{\"category\":\"涉企事项\",\"title\":\"标题\",\"content\":\"正文\",\"source\":\"来源\",\"publishDate\":\"2026-11-12\",\"originalUrl\":\"https://example.com\"}";
        mvc.perform(post("/admin/investment/articles").header("Authorization", "Bearer test-token")
            .requestAttr("userId", 1L).contentType(MediaType.APPLICATION_JSON).content(article))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        verify(jdbc).update("INSERT INTO investment_articles(category,title,content,source,created_by,publish_date,original_url) VALUES (?,?,?,?,?,?,?)",
            "涉企事项", "标题", "正文", "来源", 1L, LocalDate.of(2026, 11, 12), "https://example.com");
        when(jdbc.update("UPDATE investment_articles SET category=?,title=?,content=?,source=?,publish_date=?,original_url=?,status='PENDING',reason=NULL,reviewed_by=NULL,version=version+1 WHERE id=? AND version=?",
            "涉企事项", "标题", "正文", "来源", LocalDate.of(2026, 11, 12), "https://example.com", 4L, 0L)).thenReturn(1);
        when(jdbc.update("UPDATE investment_consultations SET reply=?,status='REPLIED',replied_by=?,replied_at=CURRENT_TIMESTAMP,version=version+1 WHERE id=? AND version=?",
            "已回复", 1L, 2L, 0L)).thenReturn(1);
        mvc.perform(put("/admin/investment/articles/4?version=0").header("Authorization", "Bearer test-token")
            .requestAttr("userId", 1L).contentType(MediaType.APPLICATION_JSON).content(article))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        verify(jdbc).update("UPDATE investment_articles SET category=?,title=?,content=?,source=?,publish_date=?,original_url=?,status='PENDING',reason=NULL,reviewed_by=NULL,version=version+1 WHERE id=? AND version=?",
            "涉企事项", "标题", "正文", "来源", LocalDate.of(2026, 11, 12), "https://example.com", 4L, 0L);
        when(admin.getRole()).thenReturn(AdminUser.Role.SUPER_ADMIN);
        when(jdbc.update("UPDATE investment_articles SET category=?,title=?,content=?,source=?,publish_date=?,original_url=?,version=version+1 WHERE id=? AND version=?",
            "涉企事项", "标题", "正文", "来源", LocalDate.of(2026, 11, 12), "https://example.com", 4L, 0L)).thenReturn(1);
        mvc.perform(put("/admin/investment/articles/4?version=0").header("Authorization", "Bearer test-token")
            .requestAttr("userId", 1L).contentType(MediaType.APPLICATION_JSON).content(article))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        verify(jdbc).update("UPDATE investment_articles SET category=?,title=?,content=?,source=?,publish_date=?,original_url=?,version=version+1 WHERE id=? AND version=?",
            "涉企事项", "标题", "正文", "来源", LocalDate.of(2026, 11, 12), "https://example.com", 4L, 0L);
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
