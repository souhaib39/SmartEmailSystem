package com.souhaib.SmartEmailSystem.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;
    
    private final long EXPIRATION = 1000 * 60 * 60 * 24; 

    // ✅ تغيير 1: SecretKey بدلاً من Key
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // ✅ تغيير 2: API جديد للبناء
    public String generateToken(String emailAddress) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + EXPIRATION);
        
        return Jwts.builder()
                   .subject(emailAddress)        
                   .issuedAt(now)               
                   .expiration(expiry)           
                   .signWith(getSigningKey())   
                   .compact();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())     
                .build()
                .parseSignedClaims(token)         
                .getPayload();                   
    }

    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            final String email = extractEmail(token);
            return email.equals(userDetails.getUsername()) 
                   && !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isTokenExpired(String token) {
        try {
            return extractAllClaims(token)
                    .getExpiration()
                    .before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}