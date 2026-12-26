package com.sporty.feeds.integration.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class FeedEndpointsTest {

    private static final String ALPHA = "/provider-alpha/feed";
    private static final String BETA = "/provider-beta/feed";
    private static final String PUBLISHED = "Published to queue: ";

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JsonMapper jsonMapper;

    private CapturedOutput output;

    @BeforeEach
    void captureLog(CapturedOutput output) {
        this.output = output;
    }

    @Test
    void should_publishStandardMessage_when_alphaSendsOdds() {
        assertAccepted(ALPHA, """
                {"msg_type": "odds_update", "event_id": "ev123", "values": {"1": 2.0, "X": 3.1, "2": 3.8}}
                """);

        assertPublished("""
                {"type": "ODDS_CHANGE", "provider": "PROVIDER_ALPHA", "eventId": "ev123",
                 "market": "MATCH_RESULT_1X2", "odds": {"HOME": 2.0, "DRAW": 3.1, "AWAY": 3.8}}
                """);
    }

    @Test
    void should_publishStandardMessage_when_alphaSendsSettlement() {
        assertAccepted(ALPHA, """
                {"msg_type": "settlement", "event_id": "ev123", "outcome": "1"}
                """);

        assertPublished("""
                {"type": "BET_SETTLEMENT", "provider": "PROVIDER_ALPHA", "eventId": "ev123",
                 "market": "MATCH_RESULT_1X2", "outcome": "HOME"}
                """);
    }

    @Test
    void should_publishStandardMessage_when_betaSendsOdds() {
        assertAccepted(BETA, """
                {"type": "ODDS", "event_id": "ev456", "odds": {"home": 1.95, "draw": 3.2, "away": 4.0}}
                """);

        assertPublished("""
                {"type": "ODDS_CHANGE", "provider": "PROVIDER_BETA", "eventId": "ev456",
                 "market": "MATCH_RESULT_1X2", "odds": {"HOME": 1.95, "DRAW": 3.2, "AWAY": 4.0}}
                """);
    }

    @Test
    void should_publishStandardMessage_when_betaSendsSettlement() {
        assertAccepted(BETA, """
                {"type": "SETTLEMENT", "event_id": "ev456", "result": "away"}
                """);

        assertPublished("""
                {"type": "BET_SETTLEMENT", "provider": "PROVIDER_BETA", "eventId": "ev456",
                 "market": "MATCH_RESULT_1X2", "outcome": "AWAY"}
                """);
    }

    @Test
    void should_accept_when_messageHasUnknownField() {
        assertAccepted(ALPHA, """
                {"msg_type": "settlement", "event_id": "ev123", "outcome": "X", "venue": "Wembley"}
                """);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"abc\"", "true", "null", "9.5", "{\"a\": 1}", "[1, \"b\"]"})
    void should_ignoreUnknownFieldInsideOdds_when_alphaSendsOne(String extraValue) {
        assertAccepted(ALPHA, """
                {"msg_type": "odds_update", "event_id": "ev123",
                 "values": {"1": 2.0, "X": 3.1, "2": 3.8, "note": %s}}
                """.formatted(extraValue));

        assertPublished("""
                {"type": "ODDS_CHANGE", "provider": "PROVIDER_ALPHA", "eventId": "ev123",
                 "market": "MATCH_RESULT_1X2", "odds": {"HOME": 2.0, "DRAW": 3.1, "AWAY": 3.8}}
                """);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"abc\"", "true", "null", "9.5", "{\"a\": 1}", "[1, \"b\"]"})
    void should_ignoreUnknownFieldInsideOdds_when_betaSendsOne(String extraValue) {
        assertAccepted(BETA, """
                {"type": "ODDS", "event_id": "ev456",
                 "odds": {"home": 1.95, "draw": 3.2, "away": 4.0, "note": %s}}
                """.formatted(extraValue));

        assertPublished("""
                {"type": "ODDS_CHANGE", "provider": "PROVIDER_BETA", "eventId": "ev456",
                 "market": "MATCH_RESULT_1X2", "odds": {"HOME": 1.95, "DRAW": 3.2, "AWAY": 4.0}}
                """);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            {"event_id": "ev1", "outcome": "1"}                                             | msg_type is required
            {"msg_type": "settlement", "outcome": "1"}                                      | event_id is required
            {"msg_type": "settlement", "event_id": " ", "outcome": "1"}                     | event_id is required
            {}                                                                              | event_id is required; msg_type is required
            {"msg_type": "cancel", "event_id": "ev1"}                                       | msg_type must be one of odds_update, settlement
            {"msg_type": "settlement", "event_id": "ev1", "outcome": "home"}                | outcome must be one of 1, X, 2
            {"msg_type": "odds_update", "event_id": "ev1", "values": {"1": 2.0, "X": 3.1}}  | values.2 is required
            {"msg_type": "odds_update", "event_id": "ev1", "values": {"1": "2.0"}}          | values.1 has a value of the wrong type
            {"msg_type": "settlement", "event_id": 1, "outcome": "1"}                       | event_id has a value of the wrong type
            """)
    void should_return400NamingTheProblem_when_messageIsInvalid(String body, String expectedDetail) {
        MvcTestResult result = post(ALPHA, body);

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().extractingPath("$.detail").isEqualTo(expectedDetail);
        assertThat(result).bodyJson().extractingPath("$.errorCode").isEqualTo("INVALID_FEED_MESSAGE");
        assertThat(publishedMessages()).isEmpty();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            /provider-alpha/feed | {"msg_type": "settlement", "event_id": "%s", "outcome": "1"}
            /provider-beta/feed  | {"type": "SETTLEMENT", "event_id": "%s", "result": "home"}
            """)
    void should_limitEventIdTo100Characters_when_messageIsReceived(String path, String body) {
        MvcTestResult tooLong = post(path, body.formatted("x".repeat(101)));

        assertThat(tooLong).hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.detail").isEqualTo("event_id must be at most 100 characters");
        assertThat(publishedMessages()).isEmpty();
        assertAccepted(path, body.formatted("x".repeat(100)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "null",
            "{\"type\":",
            "[{\"type\": \"SETTLEMENT\", \"event_id\": \"ev1\", \"result\": \"home\"}]",
            "{\"type\": \"SETTLEMENT\", \"event_id\": \"ev1\", \"result\": \"home\"} {}"
    })
    void should_return400_when_bodyIsNotASingleJsonObject(String body) {
        MvcTestResult result = post(BETA, body);

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.detail").isEqualTo("Request body must be a single valid JSON object");
        assertThat(result).bodyJson().extractingPath("$.errorCode").isEqualTo("INVALID_FEED_MESSAGE");
        assertThat(publishedMessages()).isEmpty();
    }

    @Test
    void should_return415_when_contentTypeIsNotJson() {
        assertThat(mvc.post().uri(ALPHA).contentType(MediaType.TEXT_PLAIN).content("{}"))
                .hasStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .bodyJson().doesNotHavePath("$.errorCode");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            application/json | {}                                             | 400
            application/json | {"msg_type": "cancel", "event_id": "ev1"}      | 400
            application/json | {"msg_type":                                   | 400
            text/plain       | {}                                             | 415
            """)
    void should_returnRequestIdInErrorBody_when_requestFails(String contentType, String body, int expectedStatus) {
        MvcTestResult result = mvc.post().uri(ALPHA).contentType(contentType).content(body)
                .header("X-Request-Id", "test-request-1").exchange();

        assertThat(result).hasStatus(expectedStatus).hasHeader("X-Request-Id", "test-request-1")
                .bodyJson().extractingPath("$.requestId").isEqualTo("test-request-1");
    }

    @Test
    void should_logOneWarningWithRequestId_when_messageIsRejected() {
        mvc.post().uri(ALPHA).contentType(MediaType.APPLICATION_JSON).header("X-Request-Id", "test-request-1")
                .content("{\"msg_type\": \"odds_update\", \"event_id\": \"ev1\", \"values\": {\"1\": \"x\"}}")
                .exchange();

        assertThat(output.getOut().lines().filter(line -> line.contains("Rejected feed message")))
                .singleElement().asString()
                .contains("WARN", "[test-request-1]", "values.1 has a value of the wrong type");
    }

    /** Reads the mock queue's messages from the log, because that is the only place it sends them. */
    private List<String> publishedMessages() {
        return output.getOut().lines()
                .filter(line -> line.contains(PUBLISHED))
                .map(line -> line.substring(line.indexOf(PUBLISHED) + PUBLISHED.length()))
                .toList();
    }

    private MvcTestResult post(String path, String body) {
        return mvc.post().uri(path).contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }

    private void assertAccepted(String path, String body) {
        assertThat(post(path, body)).hasStatus(HttpStatus.ACCEPTED).body().isEmpty();
        assertThat(publishedMessages()).hasSize(1);
    }

    /** Compares everything except the id and time, which this service generates. */
    private void assertPublished(String expectedJson) {
        var actual = jsonMapper.readTree(publishedMessages().getFirst()).asObject();
        assertThat(actual.has("messageId")).isTrue();
        assertThat(actual.get("receivedAt").asString()).endsWith("Z");
        actual.remove(List.of("messageId", "receivedAt"));
        assertThat(jsonMapper.readTree(actual.toString())).isEqualTo(jsonMapper.readTree(expectedJson));
    }
}
