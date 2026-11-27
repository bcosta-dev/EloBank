package com.elobank.auth;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@Profile("dev")
@ConditionalOnProperty(name = "app.auth.bootstrap.enabled", havingValue = "true")
class DevelopmentOperator implements ApplicationRunner {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    private final Environment environment;

    DevelopmentOperator(JdbcTemplate jdbc, PasswordEncoder encoder, Environment environment) {
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        String username = environment.getRequiredProperty("APP_AUTH_BOOTSTRAP_USERNAME");
        String password = environment.getRequiredProperty("APP_AUTH_BOOTSTRAP_PASSWORD");
        if (!username.matches("[A-Za-z0-9._@+-]{3,100}")) {
            throw new IllegalArgumentException("APP_AUTH_BOOTSTRAP_USERNAME must have 3 to 100 valid characters");
        }
        if (password.isBlank() || password.codePointCount(0, password.length()) < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("APP_AUTH_BOOTSTRAP_PASSWORD must have at least 12 characters and at most 72 UTF-8 bytes");
        }
        jdbc.update("""
                INSERT INTO auth_users (username, password_hash, role)
                VALUES (?, ?, ?)
                ON CONFLICT (username) DO NOTHING
                """, username, encoder.encode(password), Role.OPERATOR.name());
    }
}
