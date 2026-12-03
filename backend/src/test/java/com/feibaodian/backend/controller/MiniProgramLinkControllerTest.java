package com.feibaodian.backend.controller;

import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.AdminUserRepository;
import com.feibaodian.backend.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MiniProgramLinkControllerTest {
    private static final String BUTTONS = "/home/mini-program-buttons";
    private static final String EDIT_BUTTONS = "/admin/mini-program-buttons";

    @Test
    void storesVisibilityForEditorsAndKeepsLegacyButtonsResponse() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:section_visibility;MODE=MySQL")) {
            JdbcTemplate jdbc = spy(new JdbcTemplate(new SingleConnectionDataSource(connection, true)));
            jdbc.execute(Files.readString(Path.of("../database/mini_program_section_visibility.sql")));
            jdbc.execute(Files.readString(Path.of("../database/mini_program_buttons.sql")));
            jdbc.execute(Files.readString(Path.of("../database/mini_program_button_priorities.sql")));
            doReturn(List.of(Map.of("name", "法律咨询"))).when(jdbc).queryForList(anyString());

            JwtUtil jwt = mock(JwtUtil.class);
            when(jwt.isAdminToken("editor")).thenReturn(true);
            when(jwt.isAdminToken("readonly")).thenReturn(true);
            AdminUserRepository admins = mock(AdminUserRepository.class);
            when(admins.findById(1L)).thenReturn(Optional.of(admin(AdminUser.Role.SUPER_ADMIN)));
            when(admins.findById(2L)).thenReturn(Optional.of(admin(AdminUser.Role.READONLY)));
            MockMvc mvc = MockMvcBuilders.standaloneSetup(new MiniProgramLinkController(jdbc, jwt, admins)).build();

            mvc.perform(get(BUTTONS).param("includeVisibility", "true"))
                .andExpect(jsonPath("$.data.otherSectionHidden").value(false))
                .andExpect(jsonPath("$.data.sectionOrder").value(
                    contains("search", "carousel", "modules", "ads", "quick", "policy", "news")))
                .andExpect(jsonPath("$.data.buttons[0].name").value("法律咨询"))
                .andExpect(jsonPath("$.data.buttons[1].name").value("垠上鲜"))
                .andExpect(jsonPath("$.data.buttons[1].targetType").value("mini"))
                .andExpect(jsonPath("$.data.buttons[1].appId").value("wx05672d98a7059c3a"));
            mvc.perform(update("mini-program", 1L, "{\"otherSectionHidden\":true}"))
                .andExpect(status().isUnauthorized());
            mvc.perform(update("readonly", 2L, "{\"otherSectionHidden\":true}"))
                .andExpect(status().isForbidden());
            mvc.perform(update("editor", 1L, "{}")).andExpect(status().isBadRequest());
            mvc.perform(get(BUTTONS).param("includeVisibility", "true"))
                .andExpect(jsonPath("$.data.otherSectionHidden").value(false));

            mvc.perform(update("editor", 1L, "{\"otherSectionHidden\":true}"))
                .andExpect(jsonPath("$.data").value(true));
            mvc.perform(get(BUTTONS).param("includeVisibility", "true"))
                .andExpect(jsonPath("$.data.otherSectionHidden").value(true))
                .andExpect(jsonPath("$.data.buttons[0].name").value("法律咨询"));
            mvc.perform(get(BUTTONS))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("法律咨询"));

            mvc.perform(update("editor", 1L, "{\"otherSectionHidden\":false}"))
                .andExpect(jsonPath("$.data").value(false));
            mvc.perform(get(BUTTONS).param("includeVisibility", "true"))
                .andExpect(jsonPath("$.data.otherSectionHidden").value(false));
        }
    }

    @Test
    void validatesNewSectionsAndProtectsFixedDestinations() throws Exception {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        JwtUtil jwt = mock(JwtUtil.class);
        when(jwt.isAdminToken("editor")).thenReturn(true);
        AdminUserRepository admins = mock(AdminUserRepository.class);
        when(admins.findById(1L)).thenReturn(Optional.of(admin(AdminUser.Role.SUPER_ADMIN)));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new MiniProgramLinkController(jdbc, jwt, admins)).build();

        mvc.perform(saveButton("""
            {"builtinKey":"功能模块:社会治理","section":"功能模块","name":"社会治理","image":"/service-icons/legal.png",
             "targetType":"mini","appId":"wx1234567890abcdef","path":"pages/report/index"}
            """)).andExpect(jsonPath("$.success").value(true));
        mvc.perform(saveButton("""
            {"section":"快捷服务","name":"查询","image":"/service-icons/legal.png",
             "targetType":"internal","appId":"","path":"pages/index/index"}
            """)).andExpect(jsonPath("$.success").value(true));
        mvc.perform(saveButton("""
            {"section":"快捷服务","name":"找充电桩","image":"/service-icons/navigation.png",
             "targetType":"mini","appId":"","path":"#小程序://腾讯地图/找充电桩/b6FqXv830qJDpsr"}
            """)).andExpect(jsonPath("$.success").value(true));
        mvc.perform(saveButton("""
            {"section":"快捷服务","name":"找充电桩","image":"/service-icons/navigation.png",
             "targetType":"internal","appId":"","path":"#小程序://腾讯地图/找充电桩/b6FqXv830qJDpsr"}
            """)).andExpect(status().isBadRequest());
        mvc.perform(saveButton("""
            {"section":"首页广告位","name":"广告","image":"/images/buttons/banner.webp",
             "targetType":"web","appId":"","path":"https://example.com"}
            """)).andExpect(jsonPath("$.success").value(true));
        mvc.perform(saveButton("""
            {"builtinKey":"民生服务:产业发展","section":"功能模块","name":"产业发展","image":"/service-icons/township.png",
             "targetType":"internal","appId":"","path":"pages/index/index"}
            """)).andExpect(jsonPath("$.success").value(true));
        mvc.perform(delete(EDIT_BUTTONS + "/builtin").param("key", "首页广告位:垠上鲜")
                .header("Authorization", "Bearer editor").requestAttr("userId", 1L))
            .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void persistsCoreModuleChangesAndBuiltinDeletions() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:core_modules;MODE=MySQL;DATABASE_TO_LOWER=TRUE")) {
            JdbcTemplate jdbc = new JdbcTemplate(new SingleConnectionDataSource(connection, true));
            for (String table : List.of("mini_program_buttons", "deleted_builtin_buttons", "mini_program_button_priorities", "mini_program_section_visibility")) {
                jdbc.execute(Files.readString(Path.of("../database/" + table + ".sql")));
            }
            JwtUtil jwt = mock(JwtUtil.class);
            when(jwt.isAdminToken("editor")).thenReturn(true);
            AdminUserRepository admins = mock(AdminUserRepository.class);
            when(admins.findById(1L)).thenReturn(Optional.of(admin(AdminUser.Role.SUPER_ADMIN)));
            MockMvc mvc = MockMvcBuilders.standaloneSetup(new MiniProgramLinkController(jdbc, jwt, admins)).build();
            String body = """
                {"section":"功能模块","priority":20,"name":"社区报名","description":"社区活动预约","backgroundImage":"buttons/community.jpg","image":"/service-icons/legal.png",
                 "targetType":"internal","appId":"","path":"pages/index/index"}
                """;
            String unopened = body.replace("\"internal\"", "\"unavailable\"");
            mvc.perform(saveButton(unopened)).andExpect(status().isBadRequest());
            mvc.perform(saveButton(unopened.replace("pages/index/index", ""))).andExpect(jsonPath("$.success").value(true));
            mvc.perform(get(BUTTONS)).andExpect(jsonPath("$.data[0].targetType").value("unavailable"))
                .andExpect(jsonPath("$.data[0].path").value(""));
            Long buttonId = jdbc.queryForObject("SELECT id FROM mini_program_buttons", Long.class);
            String customPriority = "$.data.buttonPriorities['custom-" + buttonId + "']";
            mvc.perform(get(BUTTONS).param("includeVisibility", "true")).andExpect(jsonPath(customPriority).value(20));
            for (String change : List.of("{\"buttonId\":" + buttonId + ",\"priority\":0}",
                    "{\"builtinKey\":\"功能模块:社会治理\",\"priority\":8}",
                    "{\"builtinKey\":\"功能模块:社会治理\",\"priority\":2}")) {
                mvc.perform(put(EDIT_BUTTONS + "/priority").header("Authorization", "Bearer editor").requestAttr("userId", 1L)
                    .contentType(MediaType.APPLICATION_JSON).content(change)).andExpect(jsonPath("$.success").value(true));
            }
            mvc.perform(get(BUTTONS).param("includeVisibility", "true"))
                .andExpect(jsonPath(customPriority).value(0))
                .andExpect(jsonPath("$.data.buttonPriorities['功能模块:社会治理']").value(2));
            mvc.perform(put(EDIT_BUTTONS + "/" + buttonId).header("Authorization", "Bearer editor").requestAttr("userId", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.replace("社区报名", "活动报名").replace("社区活动预约", "查看活动并报名").replace("/service-icons/legal.png", "")))
                .andExpect(jsonPath("$.success").value(true));
            mvc.perform(get(BUTTONS)).andExpect(jsonPath("$.data[0].section").value("功能模块"))
                .andExpect(jsonPath("$.data[0].targetType").value("internal"))
                .andExpect(jsonPath("$.data[0].image").value(""))
                .andExpect(jsonPath("$.data[0].backgroundImage").value("buttons/community.jpg"))
                .andExpect(jsonPath("$.data[0].description").value("查看活动并报名"))
                .andExpect(jsonPath("$.data[0].name").value("活动报名"));
            mvc.perform(get(BUTTONS).param("includeVisibility", "true")).andExpect(jsonPath(customPriority).value(20));
            mvc.perform(delete(EDIT_BUTTONS + "/" + buttonId).header("Authorization", "Bearer editor").requestAttr("userId", 1L))
                .andExpect(jsonPath("$.success").value(true));
            mvc.perform(get(BUTTONS).param("includeVisibility", "true")).andExpect(jsonPath(customPriority).doesNotExist());
            jdbc.update("INSERT INTO mini_program_buttons(builtin_key, section, name, image) VALUES (?, ?, ?, '')",
                "功能模块:智慧政务", "功能模块", "智慧政务");
            mvc.perform(get(BUTTONS)).andExpect(jsonPath("$.data.length()").value(0));
            for (String key : List.of("功能模块:社会治理", "功能模块:惠民服务", "功能模块:数字劳务", "政务服务:政府通讯录",
                    "民生服务:产业发展", "政务服务:招商服务", "政务服务:甘快办", "民生服务:菜鸟速递")) {
                mvc.perform(delete(EDIT_BUTTONS + "/builtin").param("key", key)
                    .header("Authorization", "Bearer editor").requestAttr("userId", 1L))
                    .andExpect(jsonPath("$.success").value(true));
            }
            mvc.perform(get(BUTTONS)).andExpect(jsonPath("$.data.length()").value(8))
                .andExpect(jsonPath("$.data[?(@.deleted == 1)]", hasSize(8)));
        }
    }

    private MockHttpServletRequestBuilder saveButton(String body) {
        return post(EDIT_BUTTONS).header("Authorization", "Bearer editor").requestAttr("userId", 1L)
            .contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private AdminUser admin(AdminUser.Role role) {
        AdminUser admin = new AdminUser();
        admin.setStatus(AdminUser.Status.ACTIVE);
        admin.setRole(role);
        return admin;
    }

    private MockHttpServletRequestBuilder update(String token, Long id, String body) {
        return put("/admin/mini-program-sections/other-visibility")
            .header("Authorization", "Bearer " + token).requestAttr("userId", id)
            .contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
