package com.sporty.feeds.security;

import com.sporty.feeds.domain.Provider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Identifies the calling provider by its API key. A request without a valid key continues as
 * anonymous, so that {@code SecurityConfig} alone decides which paths need one.
 *
 * <p>Not a Spring bean, because Spring Boot would also register it outside the security chain.
 */
@RequiredArgsConstructor
public class ApiKeyFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-API-Key";

    private final ApiKeyProperties properties;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String apiKey = request.getHeader(HEADER);
        if (apiKey != null) {
            findProvider(apiKey).ifPresent(ApiKeyFilter::authenticate);
        }
        chain.doFilter(request, response);
    }

    private Optional<Provider> findProvider(String apiKey) {
        return properties.getApiKeys().entrySet().stream()
                .filter(entry -> isSameKey(entry.getValue(), apiKey))
                .map(Map.Entry::getKey)
                .findFirst();
    }

    /** Takes the same time wherever the keys differ, so response times don't help anyone guess a key. */
    private static boolean isSameKey(String expected, String actual) {
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }

    private static void authenticate(Provider provider) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                provider, null, List.of(new SimpleGrantedAuthority(provider.name()))));
        SecurityContextHolder.setContext(context);
    }
}
