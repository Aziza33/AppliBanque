package com.AppliBanque.Appli.infrastructure.driving.security;

import com.AppliBanque.Appli.domain.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtTokenService {

    private final SecretKey secretKey;
    private final long expirationSeconds;

    // Injection de la configuration JWT
    public JwtTokenService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.expiration-seconds}")
            long expirationSeconds
    ) {
        this.secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );

        if (expirationSeconds <= 0) {
            throw new IllegalArgumentException(
                    "La durée de validité du JWT doit être positive"
            );
        }

        this.expirationSeconds = expirationSeconds;
    }

    // Générer un token JWT signé
    public String generateToken(User user) {

        Instant now = Instant.now();

        return Jwts.builder()
                .subject(user.login())
                .claim("clientId", user.clientId())
                .issuedAt(Date.from(now))
                .expiration(Date.from(
                        now.plusSeconds(expirationSeconds)
                ))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    // Vérifier le token et récupérer l'identité
    public UserPrincipal validateToken(String token) {

        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String login = claims.getSubject();

        String clientId = claims.get(
                "clientId",
                String.class
        );

        if (login == null || login.isBlank()
                || clientId == null || clientId.isBlank()
                || claims.getExpiration() == null) {

            throw new IllegalArgumentException(
                    "Token JWT invalide"
            );
        }

        return new UserPrincipal(login, clientId);
    }
}