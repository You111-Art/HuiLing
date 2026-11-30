package com.feibaodian.backend.config;

import com.feibaodian.backend.entity.AdminUser;
import com.feibaodian.backend.repository.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "admin.setup.id")
public class AdminCredentialInitializer implements ApplicationRunner {
    private final AdminUserRepository admins;
    private final Environment environment;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        AdminUser account = admins.findById(environment.getRequiredProperty("admin.setup.id", Long.class))
                .orElseThrow(() -> new IllegalArgumentException("待初始化的管理员 ID 不存在"));
        if (account.getPasswordHash() != null) return;
        String name = environment.getRequiredProperty("admin.setup.username");
        String password = environment.getRequiredProperty("admin.setup.password");
        if (!name.matches("[a-zA-Z0-9_.-]{3,50}") || password.trim().isEmpty() || password.length() < 8
                || password.length() > 64 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("管理员初始账号名或密码格式不符合要求");
        }
        account.setUsername(name);
        account.setPasswordHash(new BCryptPasswordEncoder(12).encode(password));
    }
}
