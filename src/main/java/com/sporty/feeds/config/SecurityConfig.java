package com.sporty.feeds.config;

import com.sporty.feeds.domain.Provider;
import com.sporty.feeds.security.ApiKeyFilter;
import com.sporty.feeds.security.ApiKeyProperties;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableConfigurationProperties(ApiKeyProperties.class)
public class SecurityConfig {

    /**
     * Lets each provider use only its own endpoint. A path without a rule is refused, so a new
     * provider's endpoint stays closed until it gets one.
     *
     * @param errors passes security errors to {@code GlobalExceptionHandler}, so they look like all others
     */
    @Bean
    SecurityFilterChain filterChain(
            HttpSecurity http,
            ApiKeyProperties apiKeys,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver errors) {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/actuator/health/**").permitAll()
                        .requestMatchers("/provider-alpha/**").hasAuthority(Provider.PROVIDER_ALPHA.name())
                        .requestMatchers("/provider-beta/**").hasAuthority(Provider.PROVIDER_BETA.name())
                        .anyRequest().denyAll())
                .addFilterBefore(new ApiKeyFilter(apiKeys), UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint((request, response, ex) ->
                                errors.resolveException(request, response, null, ex))
                        .accessDeniedHandler((request, response, ex) ->
                                errors.resolveException(request, response, null, ex)))
                .build();
    }
}
