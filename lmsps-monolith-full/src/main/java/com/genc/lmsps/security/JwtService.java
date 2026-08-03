package com.genc.lmsps.security;

import com.genc.lmsps.entity.AppUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;

/**
 * Creates (signs) JWT tokens after successful login.
 *
 * JWT = JSON Web Token — a compact, signed string that proves identity.
 * The secret key in application.properties must be kept private.
 * Token TTL (time-to-live) defaults to 3600 seconds (1 hour).
 */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final long ttlSeconds;

    public JwtService(JwtEncoder jwtEncoder,
                      @Value("${security.jwt.ttl-seconds:3600}") long ttlSeconds) {
        this.jwtEncoder = jwtEncoder;
        this.ttlSeconds = ttlSeconds;
    }

    public TokenPayload issueToken(AppUser user) {
        Instant issuedAt  = Instant.now();
        Instant expiresAt = issuedAt.plusSeconds(ttlSeconds);

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer("lmsps-monolith")
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .subject(user.getUsername())
                .claim("authorities", user.getAuthorities() == null ? Set.of() : user.getAuthorities());

        if (user.getDisplayName() != null) claims.claim("displayName", user.getDisplayName());
        if (user.getStudentId()   != null) claims.claim("studentId",   user.getStudentId());
        if (user.getTeacherId()   != null) claims.claim("teacherId",   user.getTeacherId());

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
        return new TokenPayload(token, expiresAt.getEpochSecond());
    }

    public record TokenPayload(String token, long expiresAtEpochSeconds) {}
}

