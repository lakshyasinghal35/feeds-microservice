package com.sporty.feeds.unit.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.sporty.feeds.domain.Provider;
import com.sporty.feeds.security.ApiKeyFilter;
import com.sporty.feeds.security.ApiKeyProperties;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class ApiKeyFilterTest {

    private static final Map<Provider, String> KEYS = Map.of(
            Provider.PROVIDER_ALPHA, "alpha-key-0123456789-0123456789-0123",
            Provider.PROVIDER_BETA, "beta-key-0123456789-0123456789-01234");

    private final ApiKeyFilter filter = new ApiKeyFilter(new ApiKeyProperties(KEYS));
    private final MockHttpServletRequest request = new MockHttpServletRequest();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @ParameterizedTest
    @EnumSource(Provider.class)
    void should_grantOnlyThatProvider_when_keyIsValid(Provider provider) throws Exception {
        request.addHeader("X-API-Key", KEYS.get(provider));

        Authentication caller = callerDuringRequest();

        assertThat(caller.isAuthenticated()).isTrue();
        assertThat(caller.getAuthorities()).extracting(GrantedAuthority::getAuthority).containsExactly(provider.name());
        assertThat(caller.getCredentials()).isNull();
    }

    @Test
    void should_continueAsAnonymous_when_keyIsMissing() throws Exception {
        assertThat(callerDuringRequest()).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "", "wrong", "alpha-key", "ALPHA-KEY-0123456789-0123456789-0123", "alpha-key-0123456789-0123456789-01234"
    })
    void should_continueAsAnonymous_when_keyIsWrong(String key) throws Exception {
        request.addHeader("X-API-Key", key);

        assertThat(callerDuringRequest()).isNull();
    }

    private Authentication callerDuringRequest() throws ServletException, IOException {
        var reached = new AtomicBoolean();
        var caller = new AtomicReference<Authentication>();
        filter.doFilter(request, new MockHttpServletResponse(), (req, res) -> {
            reached.set(true);
            caller.set(SecurityContextHolder.getContext().getAuthentication());
        });
        assertThat(reached.get()).isTrue();
        return caller.get();
    }
}
