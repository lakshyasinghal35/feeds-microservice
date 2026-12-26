# Skill: Add JWT Auth Flow

Used by: `ai/agents/05-security.md`

## Steps

1. Login endpoint (`POST /api/v1/auth/login`) validates credentials against the stored (hashed) password, then issues an access token and a refresh token.
2. Access token: short-lived (e.g. 15 minutes), signed (HS256/RS256), claims include subject (user id), roles/authorities, issued-at, expiry.
3. Refresh token: longer-lived (e.g. 7 days), stored server-side (or as a rotating opaque token) so it can be revoked; never put sensitive authorization data in it.
4. Signing key/secret comes from an environment variable, never hardcoded.
5. `JwtAuthFilter` (a `OncePerRequestFilter`): extract `Authorization: Bearer <token>` header, validate signature + expiry, load user details, set `SecurityContextHolder` authentication — reject with `401` on any failure, no exceptions thrown past the filter.
6. Refresh endpoint (`POST /api/v1/auth/refresh`) validates the refresh token, issues a new access token, and rotates the refresh token if using rotation.
7. Logout (if stateful refresh tokens are used): revoke/delete the stored refresh token.
8. Never log token values, even at debug level.

## Example shape

```java
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            if (jwtService.isValid(token)) {
                String username = jwtService.extractUsername(token);
                UserDetails user = userDetailsService.loadUserByUsername(username);
                var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        chain.doFilter(request, response);
    }
}
```
