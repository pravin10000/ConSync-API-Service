package com.graspear.conSync.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

/** Service for generating, validating, and parsing JWT tokens. */
@Slf4j
@Service
@EnableConfigurationProperties(JwtProperties.class)
@RequiredArgsConstructor
public class JwtService {

  private final JwtProperties jwtProperties;

  /** Generates a signed HS256 JWT for the given subject. */
  public String generateToken(String subject) {
    Date now = new Date();
    Date expiry = new Date(now.getTime() + jwtProperties.expirationMs());
    return Jwts.builder()
        .subject(subject)
        .issuedAt(now)
        .expiration(expiry)
        .signWith(signingKey())
        .compact();
  }

  /** Returns true if the token signature is valid and the token is not expired. */
  public boolean validateToken(String token) {
    try {
      Jwts.parser().verifyWith(signingKey()).build().parseSignedClaims(token);
      return true;
    } catch (JwtException | IllegalArgumentException ex) {
      log.warn("Invalid JWT token: {}", ex.getMessage());
      return false;
    }
  }

  /** Extracts the subject claim from a validated token. */
  public String extractSubject(String token) {
    return parseClaims(token).getSubject();
  }

  /** Returns true if the token expiry timestamp is in the past. */
  public boolean isTokenExpired(String token) {
    return parseClaims(token).getExpiration().before(new Date());
  }

  private Claims parseClaims(String token) {
    return Jwts.parser().verifyWith(signingKey()).build().parseSignedClaims(token).getPayload();
  }

  private SecretKey signingKey() {
    return Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
  }
}
