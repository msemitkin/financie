package com.github.msemitkin.financie.lambda;

import com.amazonaws.serverless.proxy.spring.SpringBootLambdaContainerHandler;
import com.github.msemitkin.financie.FinancieApplication;
import com.github.msemitkin.financie.LocalDatabaseInitializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

import java.util.Map;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpLayerPrimerTest {
    private static Map<String, String> properties;

    @BeforeAll
    static void setUp() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        PostgreSQLContainer<?> postgres = LocalDatabaseInitializer.postgres();
        // the secret token stays empty, matching the empty BOT_TELEGRAM_WEBHOOK_SECRET_TOKEN the primer falls back to
        properties = Map.of(
            "spring.datasource.url", postgres.getJdbcUrl(),
            "spring.datasource.username", postgres.getUsername(),
            "spring.datasource.password", postgres.getPassword(),
            "bot.telegram.token", "test",
            "com.github.msemitkin.financie.googlemapsplatform.api-key", "AIzaTest"
        );
        properties.forEach(System::setProperty);
    }

    @AfterAll
    static void tearDown() {
        properties.keySet().forEach(System::clearProperty);
    }

    @Test
    void primingRequestPassesAuthAndIsIgnoredByWebhookController() throws Exception {
        var handler = SpringBootLambdaContainerHandler.getAwsProxyHandler(FinancieApplication.class);

        String response = HttpLayerPrimer.prime(handler);

        assertNotNull(response);
        assertTrue(response.contains("\"statusCode\":200"), response);
    }
}
