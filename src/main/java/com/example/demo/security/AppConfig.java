package com.example.demo.security;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    private final Dotenv dotenv = Dotenv.load();

    public String getJwtSecret() {
        return dotenv.get("JWT_SECRET");
    }

    public String getDbUsername() {
        return dotenv.get("DB_USERNAME");
    }

    public String getDbPassword() {
        return dotenv.get("DB_PASSWORD");
    }
}
