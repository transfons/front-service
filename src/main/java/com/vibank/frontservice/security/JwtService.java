package com.vibank.frontservice.security;

import com.vibank.frontservice.api.exception.UnauthorizedException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class JwtService {
    private final SecretKey key;
    private final String issuer;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.issuer}") String issuer) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.issuer = issuer;
    }

    public AuthPrincipal parse(String token) {
        try {
            var claims = Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(token).getPayload();

            Long userId = Long.valueOf(claims.getSubject());
            String username = claims.get("username", String.class);
            String sid = claims.get("sid", String.class);

            Object rawRoles = claims.get("roles");
            if (!(rawRoles instanceof List<?> list)) {
                throw new UnauthorizedException("Некорректные роли в токене");
            }
            Set<String> roles = list.stream()
                    .map(String::valueOf)
                    .collect(Collectors.toUnmodifiableSet());

            return new AuthPrincipal(userId, username, roles, Long.valueOf(sid));

        } catch (UnauthorizedException e) {
            throw e;
        } catch (Exception e) {
            throw new UnauthorizedException("Неверный access токен");
        }
    }
}