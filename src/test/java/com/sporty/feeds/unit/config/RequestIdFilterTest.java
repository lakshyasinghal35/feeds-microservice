package com.sporty.feeds.unit.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sporty.feeds.config.RequestIdFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RequestIdFilterTest {

    private static final String UUID_PATTERN = "[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}";

    private final RequestIdFilter filter = new RequestIdFilter();
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @Test
    void should_generateId_when_callerSendsNone() throws Exception {
        assertThat(idDuringRequest()).matches(UUID_PATTERN).isEqualTo(response.getHeader("X-Request-Id"));
    }

    @Test
    void should_keepCallerId_when_itIsSafe() throws Exception {
        String callerId = UUID.randomUUID().toString();
        request.addHeader("X-Request-Id", callerId);

        assertThat(idDuringRequest()).isEqualTo(callerId).isEqualTo(response.getHeader("X-Request-Id"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "", " ", "two words", "line\nbreak", "{\"a\":1}",
            "12345678901234567890123456789012345678901234567890123456789012345"
    })
    void should_replaceCallerId_when_itIsNotSafeToLog(String callerId) throws Exception {
        request.addHeader("X-Request-Id", callerId);

        assertThat(idDuringRequest()).matches(UUID_PATTERN).isEqualTo(response.getHeader("X-Request-Id"));
    }

    @Test
    void should_clearId_when_requestFails() {
        FilterChain failing = (req, res) -> {
            throw new ServletException("failed");
        };

        assertThatThrownBy(() -> filter.doFilter(request, response, failing)).isInstanceOf(ServletException.class);
        assertThat(MDC.get("requestId")).isNull();
    }

    private String idDuringRequest() throws ServletException, IOException {
        var id = new AtomicReference<String>();
        filter.doFilter(request, response, (req, res) -> id.set(MDC.get("requestId")));
        assertThat(MDC.get("requestId")).isNull();
        return id.get();
    }
}
