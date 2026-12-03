package com.feibaodian.backend.controller;

import com.feibaodian.backend.controller.ProfilePageSettingsController.Settings;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;

import static org.junit.jupiter.api.Assertions.*;

class ProfilePageSettingsControllerTest {
    @Test
    void readsDefaultAndPersistsReplacementsAndReset() throws Exception {
        try (var db = DriverManager.getConnection("jdbc:h2:mem:profile_page;MODE=MySQL")) {
            var jdbc = new JdbcTemplate(new SingleConnectionDataSource(db, true));
            jdbc.execute(Files.readString(Path.of("../database/migrations/20261201_profile_page_settings.sql")));
            var controller = new ProfilePageSettingsController(jdbc);
            assertEquals("", controller.getSettings().getData().bannerImage());
            for (String image : new String[]{"/images/profile/first.jpg", "/images/profile/second.webp"}) {
                assertTrue(controller.saveSettings(new Settings(image)).isSuccess());
                assertEquals(image, controller.getSettings().getData().bannerImage());
            }
            assertFalse(controller.saveSettings(new Settings("a".repeat(501))).isSuccess());
            assertEquals("/images/profile/second.webp", controller.getSettings().getData().bannerImage());
            assertTrue(controller.saveSettings(new Settings("")).isSuccess());
            assertEquals("", controller.getSettings().getData().bannerImage());
        }
    }
}
