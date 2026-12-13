package com.findit.config;

import com.mongodb.MongoCredential;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.mongo.MongoClientSettingsBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MongoCredentialsConfig {
    @Bean
    MongoClientSettingsBuilderCustomizer mongoCredentials(
            @Value("${findit.mongodb.username:}") String username,
            @Value("${findit.mongodb.password:}") String password) {
        if (username.isBlank() != password.isBlank()) {
            throw new IllegalStateException("Set both MONGODB_USERNAME and MONGODB_PASSWORD");
        }
        return builder -> {
            if (!username.isBlank()) {
                builder.credential(MongoCredential.createCredential(username, "admin", password.toCharArray()));
            }
        };
    }
}
