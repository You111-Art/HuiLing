package com.feibaodian.backend.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feibaodian.backend.config.WebConfig;
import com.feibaodian.backend.entity.UserFeedback;
import com.feibaodian.backend.exception.GlobalExceptionHandler;
import com.feibaodian.backend.interceptor.JwtInterceptor;
import com.feibaodian.backend.interceptor.AdminPermissionInterceptor;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.service.FeedbackImageService;
import com.feibaodian.backend.service.UserFeedbackService;
import com.feibaodian.backend.util.JwtUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.context.support.TestPropertySourceUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class FeedbackImageControllerTest {
    private static final byte[] PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+a7WQAAAAASUVORK5CYII=");
    @TempDir Path imageDir;
    private AnnotationConfigWebApplicationContext context;
    private MockMvc mvc;
    private UserFeedbackService feedbackService;
    private final ObjectMapper mapper = new ObjectMapper();

    @Configuration
    @EnableWebMvc
    @Import({ WebConfig.class, FeedbackController.class, FeedbackImageService.class, GlobalExceptionHandler.class })
    static class TestConfig {
        @Bean UserFeedbackService feedbackService() { return mock(UserFeedbackService.class); }
        @Bean AdminPermissionInterceptor adminPermissions() {
            return new AdminPermissionInterceptor(mock(AdminUserRepository.class), mock(JwtUtil.class));
        }
        @Bean JwtInterceptor jwtInterceptor() {
            JwtUtil jwt = mock(JwtUtil.class);
            when(jwt.getUserIdFromToken("user-token")).thenReturn(1L);
            return new JwtInterceptor(jwt);
        }
    }

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new MockServletContext());
        TestPropertySourceUtils.addInlinedPropertiesToEnvironment(context,
                "app.upload.image-dir=" + imageDir.toString().replace('\\', '/'),
                "app.base-url=https://feedback.example/api/");
        context.register(TestConfig.class);
        context.refresh();
        feedbackService = context.getBean(UserFeedbackService.class);
        when(feedbackService.createFeedback(any())).thenAnswer(invocation -> {
            UserFeedback feedback = invocation.getArgument(0);
            feedback.setId(7L);
            return feedback;
        });
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @AfterEach
    void tearDown() { context.close(); }

    private JsonNode upload() throws Exception {
        String response = mvc.perform(multipart("/feedback/images")
                        .file(new MockMultipartFile("file", "../../screenshot.html", "image/png", PNG))
                        .header("Authorization", "Bearer user-token"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true))
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(response).get("data");
    }

    @Test
    void uploadedScreenshotIsStoredSubmittedAndPubliclyReadable() throws Exception {
        JsonNode result = upload();
        String relativePath = result.get("relativePath").asText();
        String url = result.get("url").asText();
        assertTrue(relativePath.matches("/images/feedback/\\d{4}-\\d{2}/[a-f0-9]{32}\\.png"));
        assertEquals("https://feedback.example/api" + relativePath, url);
        assertArrayEquals(PNG, Files.readAllBytes(imageDir.resolve(relativePath.substring("/images/".length()))));

        // 客服浏览器直接加载图片，无需小程序 token 或本机临时文件。
        mvc.perform(get("/api" + relativePath).contextPath("/api"))
                .andExpect(status().isOk()).andExpect(content().bytes(PNG))
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
        mvc.perform(post("/feedback").header("Authorization", "Bearer user-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("content", "问题截图", "images", List.of(url)))))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.images[0]").value(url));
        verify(feedbackService).createFeedback(argThat(feedback -> feedback.getImages().equals(List.of(url))));
    }

    @Test
    void unsupportedEndpointMethodIsNotReportedAsServerFailure() throws Exception {
        mvc.perform(post("/feedback/7").header("Authorization", "Bearer user-token"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void uploadRequiresAuthentication() throws Exception {
        mvc.perform(multipart("/feedback/images")
                        .file(new MockMultipartFile("file", "screenshot.png", "image/png", PNG)))
                .andExpect(status().isUnauthorized());
        try (var paths = Files.list(imageDir)) {
            assertEquals(0, paths.count());
        }
    }

    @Test
    void rejectsEmptyOversizedAndUnsupportedFiles() throws Exception {
        List<MockMultipartFile> files = List.of(
                new MockMultipartFile("file", "empty.png", "image/png", new byte[0]),
                new MockMultipartFile("file", "large.png", "image/png", new byte[5 * 1024 * 1024 + 1]),
                new MockMultipartFile("file", "script.svg", "image/svg+xml", PNG));
        for (MockMultipartFile file : files) {
            mvc.perform(multipart("/feedback/images").file(file).header("Authorization", "Bearer user-token"))
                    .andExpect(jsonPath("$.success").value(false));
        }
        try (var paths = Files.list(imageDir)) {
            assertEquals(0, paths.count());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = { "wxfile://tmp/a.png", "http://tmp/a.png", "file:///a.png", "/tmp/a.png",
            "data:image/png;base64,AA==", "https://feedback.example/api/images/feedback/2026-11/00000000000000000000000000000000.png" })
    void rejectsTemporaryAndMissingImagesBeforeSavingFeedback(String image) throws Exception {
        mvc.perform(post("/feedback").header("Authorization", "Bearer user-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("content", "问题截图", "images", List.of(image)))))
                .andExpect(jsonPath("$.success").value(false));
        verify(feedbackService, never()).createFeedback(any());
    }

    @Test
    void acceptsNoImagesAndRejectsMoreThanThree() throws Exception {
        mvc.perform(post("/feedback").header("Authorization", "Bearer user-token")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"文字反馈\"}"))
                .andExpect(jsonPath("$.success").value(true));
        String url = upload().get("url").asText();
        mvc.perform(post("/feedback").header("Authorization", "Bearer user-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("content", "问题截图", "images", Collections.nCopies(4, url)))))
                .andExpect(jsonPath("$.success").value(false));
        verify(feedbackService, times(1)).createFeedback(any());
    }
}
