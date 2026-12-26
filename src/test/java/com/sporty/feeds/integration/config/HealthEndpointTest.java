package com.sporty.feeds.integration.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
class HealthEndpointTest {

    @Autowired
    private MockMvcTester mvc;

    @ParameterizedTest
    @ValueSource(strings = {"/actuator/health", "/actuator/health/liveness", "/actuator/health/readiness"})
    void should_reportUp_when_serviceIsRunning(String path) {
        assertThat(mvc.get().uri(path)).hasStatus(HttpStatus.OK).bodyJson()
                .extractingPath("$.status").isEqualTo("UP");
    }

    @Test
    void should_hideDetails_when_healthIsRead() {
        assertThat(mvc.get().uri("/actuator/health")).bodyJson().doesNotHavePath("$.components");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "/info", "/metrics", "/prometheus", "/env", "/beans", "/loggers", "/heapdump"})
    void should_return404_when_endpointIsNotExposed(String endpoint) {
        assertThat(mvc.get().uri("/actuator" + endpoint)).hasStatus(HttpStatus.NOT_FOUND);
    }
}
