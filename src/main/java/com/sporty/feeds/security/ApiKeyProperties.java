package com.sporty.feeds.security;

import com.sporty.feeds.domain.Provider;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Each provider's API key. The service doesn't start unless every provider has its own key. Errors
 * name the provider but never the key, because they end up in the logs.
 */
@Getter
@ConfigurationProperties("feeds")
public class ApiKeyProperties {

    static final int MIN_KEY_LENGTH = 32;

    private final Map<Provider, String> apiKeys;

    public ApiKeyProperties(Map<Provider, String> apiKeys) {
        this.apiKeys = apiKeys == null ? Map.of() : Map.copyOf(apiKeys);
        Set<String> usedKeys = new HashSet<>();
        for (Provider provider : Provider.values()) {
            String key = this.apiKeys.getOrDefault(provider, "");
            if (key.isBlank()) {
                throw new IllegalArgumentException("The API key for %s is not set".formatted(provider));
            }
            if (key.length() < MIN_KEY_LENGTH) {
                throw new IllegalArgumentException(
                        "The API key for %s must have at least %d characters".formatted(provider, MIN_KEY_LENGTH));
            }
            if (!usedKeys.add(key)) {
                throw new IllegalArgumentException(
                        "The API key for %s is already used by another provider".formatted(provider));
            }
        }
    }
}
