package com.feibaodian.backend.controller;

import com.feibaodian.backend.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** Explicit local integration test: applies the migration and restores help content after testing. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class HelpCenterLocalIT {
    @Autowired JdbcTemplate jdbc;
    @Autowired JwtUtil jwt;
    @Autowired TestRestTemplate http;

    @Test void migrateAndVerifyHelpCenter() throws Exception {
        org.springframework.http.client.SimpleClientHttpRequestFactory factory = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        factory.setOutputStreaming(false);
        http.getRestTemplate().setRequestFactory(factory);
        jdbc.execute(Files.readString(Path.of("../database/create_help_center.sql")));
        jdbc.execute(Files.readString(Path.of("../database/upgrade_help_center_multi.sql")));
        List<Map<String,Object>> original = jdbc.queryForList("SELECT title,content FROM help_center WHERE id=1");
        Long adminId = jdbc.queryForObject("SELECT id FROM admin_users WHERE status='ACTIVE' AND role <> 'READONLY' LIMIT 1", Long.class);
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwt.generateAdminToken(adminId));
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String,String> content = Map.of("title", "帮助中心联调", "content", "第一行：操作说明\n第二行：联系方式");
        java.util.List<Long> createdIds = new java.util.ArrayList<>();
        try {
            int beforeCount = jdbc.queryForObject("SELECT COUNT(*) FROM help_center", Integer.class);
            for (int i = 0; i < 2; i++) {
                String uniqueTitle = "integration-" + java.util.UUID.randomUUID();
                ResponseEntity<Map> added = http.exchange("/admin/help-center/articles", HttpMethod.POST,
                    new HttpEntity<>(Map.of("title", uniqueTitle, "content", "multi article"), headers), Map.class);
                Long newId = jdbc.queryForObject("SELECT id FROM help_center WHERE title=?", Long.class, uniqueTitle);
                createdIds.add(newId);
                assertEquals(true, added.getBody().get("success"));
            }
            java.util.List articles = (java.util.List) http.getForObject("/home/help-center/articles", Map.class).get("data");
            assertEquals(beforeCount + 2, articles.size());
            ResponseEntity<Map> edited = http.exchange("/admin/help-center/articles/" + createdIds.get(0), HttpMethod.PUT,
                new HttpEntity<>(content, headers), Map.class);
            assertEquals(true, edited.getBody().get("success"));
            assertEquals(content.get("content"), jdbc.queryForObject("SELECT content FROM help_center WHERE id=?", String.class, createdIds.get(0)));
            ResponseEntity<Map> saved = http.exchange("/admin/help-center", HttpMethod.PUT, new HttpEntity<>(content, headers), Map.class);
            assertEquals(HttpStatus.OK, saved.getStatusCode());
            assertEquals(true, saved.getBody().get("success"));
            Map body = http.getForObject("/home/help-center", Map.class);
            assertEquals(content, body.get("data"));
            ResponseEntity<Map> blank = http.exchange("/admin/help-center", HttpMethod.PUT, new HttpEntity<>(Map.of("title","标题","content"," "), headers), Map.class);
            assertFalse(Boolean.TRUE.equals(blank.getBody().get("success")));
            assertEquals(HttpStatus.UNAUTHORIZED, http.exchange("/admin/help-center", HttpMethod.PUT, new HttpEntity<>(content), Map.class).getStatusCode());
            headers.setBearerAuth(jwt.generateToken(adminId));
            ResponseEntity<Map> denied = http.exchange("/admin/help-center", HttpMethod.PUT, new HttpEntity<>(content, headers), Map.class);
            assertFalse(Boolean.TRUE.equals(denied.getBody().get("success")));
            assertEquals(content, http.getForObject("/home/help-center", Map.class).get("data"));
        } finally {
            for (Long id : createdIds) jdbc.update("DELETE FROM help_center WHERE id=?", id);
            if (original.isEmpty()) jdbc.update("DELETE FROM help_center WHERE id=1");
            else jdbc.update("UPDATE help_center SET title=?,content=? WHERE id=1", original.get(0).get("title"), original.get(0).get("content"));
        }
    }
}
