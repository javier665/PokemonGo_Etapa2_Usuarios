
package cl.pokemon.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

 @Value("${app.jwt.secret}")
 String secret;

 @Value("${app.jwt.expiration-ms}")
 long ttl;

 public String issue(String user) {
  return issue(user, "ADMIN");
 }

 public String issue(String user, String role) {
  long n = System.currentTimeMillis();

  return Jwts.builder()
          .subject(user)
          .claim("role", role)
          .issuedAt(new Date(n))
          .expiration(new Date(n + ttl))
          .signWith(Keys.hmacShaKeyFor(
                  secret.getBytes(StandardCharsets.UTF_8)))
          .compact();
 }

 public Claims parse(String token) {
  return Jwts.parser()
          .verifyWith(Keys.hmacShaKeyFor(
                  secret.getBytes(StandardCharsets.UTF_8)))
          .build()
          .parseSignedClaims(token)
          .getPayload();
 }
}
