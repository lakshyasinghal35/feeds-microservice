package com.sporty.feeds.unit.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.sporty.feeds.domain.Provider;
import com.sporty.feeds.security.ApiKeyProperties;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ApiKeyPropertiesTest {

    private static final String ALPHA_KEY = "a".repeat(32);
    private static final String BETA_KEY = "b".repeat(32);

    @Test
    void should_acceptKeys_when_eachProviderHasItsOwn() {
        assertThat(keys(ALPHA_KEY, BETA_KEY).getApiKeys())
                .containsEntry(Provider.PROVIDER_ALPHA, ALPHA_KEY)
                .containsEntry(Provider.PROVIDER_BETA, BETA_KEY);
    }

    @Test
    void should_fail_when_noKeysAreConfigured() {
        assertThatIllegalArgumentException().isThrownBy(() -> new ApiKeyProperties(null));
    }

    @Test
    void should_fail_when_aProviderHasNoKey() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new ApiKeyProperties(Map.of(Provider.PROVIDER_ALPHA, ALPHA_KEY)))
                .withMessage("The API key for PROVIDER_BETA is not set");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "                                        "})
    void should_fail_when_keyIsBlank(String key) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> keys(ALPHA_KEY, key))
                .withMessage("The API key for PROVIDER_BETA is not set");
    }

    @Test
    void should_failWithoutShowingKey_when_keyIsTooShort() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> keys(ALPHA_KEY, "b".repeat(31)))
                .withMessage("The API key for PROVIDER_BETA must have at least 32 characters");
    }

    @Test
    void should_failWithoutShowingKey_when_providersShareAKey() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> keys(ALPHA_KEY, ALPHA_KEY))
                .withMessage("The API key for PROVIDER_BETA is already used by another provider");
    }

    @Test
    void should_hideKeys_when_convertedToText() {
        assertThat(keys(ALPHA_KEY, BETA_KEY).toString()).doesNotContain(ALPHA_KEY, BETA_KEY);
    }

    private static ApiKeyProperties keys(String alphaKey, String betaKey) {
        return new ApiKeyProperties(Map.of(Provider.PROVIDER_ALPHA, alphaKey, Provider.PROVIDER_BETA, betaKey));
    }
}
