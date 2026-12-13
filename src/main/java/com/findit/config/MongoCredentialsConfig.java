package com.findit.config;

import com.mongodb.ConnectionString;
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
            @Value("${findit.mongodb.password:}") String password,
            @Value("${spring.data.mongodb.uri}") String uri) {
        boolean uriHasCredentials = new ConnectionString(uri).getCredential() != null;
        if (!uriHasCredentials && username.isBlank() != password.isBlank()) {
            throw new IllegalStateException("Set both MONGODB_USERNAME and MONGODB_PASSWORD");
        }
        return builder -> {
            if (!uriHasCredentials && !username.isBlank()) {
                builder.credential(MongoCredential.createCredential(username, "admin", password.toCharArray()));
            }
        };
    }
}
