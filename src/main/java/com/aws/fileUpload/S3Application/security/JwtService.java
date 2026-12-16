package com.aws.fileUpload.S3Application.security;
import io.jsonwebtoken.Jwts; import io.jsonwebtoken.security.Keys; import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Service; import javax.crypto.SecretKey; import java.nio.charset.StandardCharsets; import java.time.Duration; import java.time.Instant; import java.util.Date;
@Service public class JwtService { private final SecretKey key; private final Duration lifetime;
 public JwtService(@Value("${security.jwt.secret:change-this-secret-to-a-long-value-at-least-32-chars}") String secret,@Value("${security.jwt.expiration:PT1H}") Duration lifetime){if(secret.getBytes(StandardCharsets.UTF_8).length<32)throw new IllegalArgumentException("JWT secret must be at least 32 bytes"); key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));this.lifetime=lifetime;}
 public String createToken(String user){Instant n=Instant.now();return Jwts.builder().subject(user).issuedAt(Date.from(n)).expiration(Date.from(n.plus(lifetime))).signWith(key).compact();}
 public String username(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();}}
