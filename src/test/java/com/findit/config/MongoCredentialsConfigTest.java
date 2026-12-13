package com.findit.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.mongo.MongoClientSettingsBuilderCustomizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MongoCredentialsConfigTest {
    private final MongoCredentialsConfig config = new MongoCredentialsConfig();

    @Test
    void connectionStringCredentialsTakePrecedenceOverLegacyCredentials() {
        String uri = "mongodb://uri-user:uri-password@localhost/findit?authSource=admin";
        MongoClientSettingsBuilderCustomizer customizer =
                config.mongoCredentials("legacy-user", "legacy-password", uri);
        MongoClientSettings.Builder builder =
                MongoClientSettings.builder().applyConnectionString(new ConnectionString(uri));

        customizer.customize(builder);
        MongoClientSettings settings = builder.build();

        assertEquals("uri-user", settings.getCredential().getUserName());
    }

    @Test
    void legacyCredentialsRemainSupportedWhenUriHasNone() {
        String uri = "mongodb://localhost/findit";
        MongoClientSettingsBuilderCustomizer customizer =
                config.mongoCredentials("legacy-user", "legacy-password", uri);
        MongoClientSettings.Builder builder =
                MongoClientSettings.builder().applyConnectionString(new ConnectionString(uri));

        customizer.customize(builder);
        MongoClientSettings settings = builder.build();

        assertNotNull(settings.getCredential());
        assertEquals("legacy-user", settings.getCredential().getUserName());
    }
}
