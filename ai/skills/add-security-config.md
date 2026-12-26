# Skill: Add/Update Security Configuration

Used by: `ai/agents/05-security.md`

## Steps

1. Create/edit a `@Configuration` class under `config/` (e.g. `SecurityConfig`), defining a `SecurityFilterChain` bean.
2. Set session management to stateless: `.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))`.
3. Disable CSRF (safe for a stateless, token-based API): `.csrf(AbstractHttpConfigurer::disable)`.
4. Explicitly list public paths (`/api/v1/auth/**`, `/v3/api-docs/**`, `/swagger-ui/**`, `/actuator/health`) as `permitAll()`; everything else `.anyRequest().authenticated()`.
5. Register the JWT filter before `UsernamePasswordAuthenticationFilter`: `.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)`.
6. Define a `PasswordEncoder` bean (`BCryptPasswordEncoder`).
7. Configure CORS explicitly via a `CorsConfigurationSource` bean — named allowed origins/methods/headers, not `*` when credentials are involved.
8. Enable method security with `@EnableMethodSecurity` so `@PreAuthorize` works on service methods.

## Example shape

```java
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/**", "/v3/api-docs/**", "/swagger-ui/**").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```
