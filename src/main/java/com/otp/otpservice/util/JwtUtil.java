package com.otp.otpservice.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Утилитарный класс для работы с JWT-токенами */
@Component
public class JwtUtil {
  @Value("${jwt.secret}")
  private String secret;

  @Value("${jwt.expiration.ms}")
  private Long expirationMs;

  /** Формирует ключ для подписи из секрета */
  private Key getSigningKey() {
    return Keys.hmacShaKeyFor(secret.getBytes());
  }

  /** Генерирует JWT токен с username и ролью */
  public String generateToken(String username, String role) {
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + expirationMs);

    return Jwts.builder()
        .setSubject(username)
        .claim("role", role)
        .setIssuedAt(now)
        .setExpiration(expiryDate)
        .signWith(getSigningKey(), SignatureAlgorithm.HS256)
        .compact();
  }

  /** Извлекает все поля из токена */
  private Claims getAllClaimsFromToken(String token) {
    return Jwts.parserBuilder()
        .setSigningKey(getSigningKey())
        .build()
        .parseClaimsJws(token)
        .getBody();
  }

  /** Возвращает username из токена */
  public String getUsernameFromToken(String token) {
    return getAllClaimsFromToken(token).getSubject();
  }

  /** Возвращает роль из токена */
  public String getRoleFromToken(String token) {
    return (String) getAllClaimsFromToken(token).get("role");
  }

  /** Проверяет валидность токена (подпись + срок действия) */
  public boolean validateToken(String token) {
    try {
      getAllClaimsFromToken(token);
      return true;
    } catch (Exception error) {
      return false;
    }
  }
}
