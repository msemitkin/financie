package com.github.msemitkin.financie.lambda;

import com.amazonaws.serverless.proxy.model.AwsProxyRequest;
import com.amazonaws.serverless.proxy.model.AwsProxyResponse;
import com.amazonaws.serverless.proxy.spring.SpringBootLambdaContainerHandler;
import com.amazonaws.services.lambda.runtime.ClientContext;
import com.amazonaws.services.lambda.runtime.CognitoIdentity;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Sends a synthetic API Gateway event through the whole HTTP stack (event parsing, filters,
 * Spring MVC, Update deserialization) before the SnapStart snapshot is taken.
 * The path is not a registered bot path, so the webhook controller ignores the update.
 */
final class HttpLayerPrimer {
    private static final Logger logger = LoggerFactory.getLogger(HttpLayerPrimer.class);
    private static final String PATH = "/snapstart-priming";

    private HttpLayerPrimer() {
    }

    /**
     * @return the raw proxy response, or null if priming failed
     */
    static String prime(SpringBootLambdaContainerHandler<AwsProxyRequest, AwsProxyResponse> handler) {
        long start = System.nanoTime();
        try {
            var output = new ByteArrayOutputStream();
            handler.proxyStream(new ByteArrayInputStream(primingEvent()), output, new PrimingContext());
            String response = output.toString(StandardCharsets.UTF_8);
            logger.info("HTTP layer primed in {} ms: {}", (System.nanoTime() - start) / 1_000_000, response);
            return response;
        } catch (Exception e) {
            logger.warn("HTTP layer priming failed", e);
            return null;
        }
    }

    private static byte[] primingEvent() throws Exception {
        String secretToken = System.getenv().getOrDefault("BOT_TELEGRAM_WEBHOOK_SECRET_TOKEN", "");
        Map<String, String> headers = Map.of(
            "Content-Type", "application/json",
            "X-Telegram-Bot-Api-Secret-Token", secretToken
        );
        Map<String, Object> event = Map.of(
            "resource", "/{proxy+}",
            "path", PATH,
            "httpMethod", "POST",
            "headers", headers,
            "multiValueHeaders", Map.of(
                "Content-Type", List.of("application/json"),
                "X-Telegram-Bot-Api-Secret-Token", List.of(secretToken)
            ),
            "requestContext", Map.of(
                "resourcePath", "/{proxy+}",
                "httpMethod", "POST",
                "path", "/Prod" + PATH,
                "stage", "Prod",
                "requestId", "snapstart-priming",
                "identity", Map.of("sourceIp", "127.0.0.1")
            ),
            "body", PrimingUpdates.message("/start"),
            "isBase64Encoded", false
        );
        return new ObjectMapper().writeValueAsBytes(event);
    }

    private static final class PrimingContext implements Context {
        @Override
        public String getAwsRequestId() {
            return "snapstart-priming";
        }

        @Override
        public String getLogGroupName() {
            return null;
        }

        @Override
        public String getLogStreamName() {
            return null;
        }

        @Override
        public String getFunctionName() {
            return System.getenv("AWS_LAMBDA_FUNCTION_NAME");
        }

        @Override
        public String getFunctionVersion() {
            return System.getenv("AWS_LAMBDA_FUNCTION_VERSION");
        }

        @Override
        public String getInvokedFunctionArn() {
            return null;
        }

        @Override
        public CognitoIdentity getIdentity() {
            return null;
        }

        @Override
        public ClientContext getClientContext() {
            return null;
        }

        @Override
        public int getRemainingTimeInMillis() {
            return 10_000;
        }

        @Override
        public int getMemoryLimitInMB() {
            return 0;
        }

        @Override
        public LambdaLogger getLogger() {
            return new LambdaLogger() {
                @Override
                public void log(String message) {
                    logger.info(message);
                }

                @Override
                public void log(byte[] message) {
                    logger.info(new String(message, StandardCharsets.UTF_8));
                }
            };
        }
    }
}
