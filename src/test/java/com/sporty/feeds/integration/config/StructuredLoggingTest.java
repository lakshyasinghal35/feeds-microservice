package com.sporty.feeds.integration.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.sporty.feeds.FeedsApplication;
import java.io.BufferedReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Runs the service in its own process, because the log format applies to a whole JVM and would
 * otherwise change the output that other tests read.
 */
@Timeout(value = 60, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class StructuredLoggingTest {

    private static final Pattern PORT = Pattern.compile("Tomcat started on port (\\d+)");
    private static final String REQUEST_ID = "test-request-1";

    private final JsonMapper jsonMapper = new JsonMapper();
    private Process service;
    private BufferedReader log;
    private int port;

    @BeforeEach
    void startWithProdProfile() throws Exception {
        service = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"),
                FeedsApplication.class.getName(),
                "--spring.profiles.active=prod",
                "--server.port=0")
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
        log = service.inputReader();
        Matcher started = PORT.matcher(nextLogLineContaining("Tomcat started on port").toString());
        assertThat(started.find()).isTrue();
        port = Integer.parseInt(started.group(1));
    }

    @AfterEach
    void stop() throws InterruptedException {
        service.destroy();
        if (!service.waitFor(10, TimeUnit.SECONDS)) {
            service.destroyForcibly();
        }
    }

    @Test
    void should_logJsonWithRequestId_when_messageIsPublished() throws Exception {
        assertThat(post("{\"type\": \"SETTLEMENT\", \"event_id\": \"ev456\", \"result\": \"away\"}")).isEqualTo(202);

        JsonNode line = nextLogLineContaining("Published to queue: ");
        assertThat(line.at("/requestId").asString()).isEqualTo(REQUEST_ID);
        assertThat(line.at("/log/level").asString()).isEqualTo("INFO");
        assertThat(line.at("/service/name").asString()).isEqualTo("feeds-microservice");
        JsonNode published = jsonMapper.readTree(line.at("/message").asString().replace("Published to queue: ", ""));
        assertThat(published.at("/eventId").asString()).isEqualTo("ev456");
    }

    @Test
    void should_logJsonWarningWithRequestId_when_messageIsRejected() throws Exception {
        assertThat(post("{\"type\": \"ODDS\", \"event_id\": \"ev456\"}")).isEqualTo(400);

        JsonNode line = nextLogLineContaining("Rejected feed message: odds is required");
        assertThat(line.at("/requestId").asString()).isEqualTo(REQUEST_ID);
        assertThat(line.at("/log/level").asString()).isEqualTo("WARN");
    }

    private int post(String body) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/provider-beta/feed"))
                .header("Content-Type", "application/json")
                .header("X-Request-Id", REQUEST_ID)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try (var client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build()) {
            return client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
        }
    }

    /** Parses every line on the way, so output that is not JSON fails the test. */
    private JsonNode nextLogLineContaining(String text) throws Exception {
        String line;
        while ((line = log.readLine()) != null) {
            JsonNode parsed = jsonMapper.readTree(line);
            if (parsed.at("/message").asString().contains(text)) {
                return parsed;
            }
        }
        throw new AssertionError("The service stopped before logging: " + text);
    }
}
