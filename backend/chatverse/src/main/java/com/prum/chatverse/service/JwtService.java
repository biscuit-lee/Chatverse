package com.prum.chatverse.service;

import java.security.Key;
import java.util.Base64;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    private final Key secretKey;
    private final long expirationMs = 1000 * 60 * 60;  //1h

    public JwtService(@Value("${chatverse.jwt.secret:}") String configuredSecret) {
        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(configuredSecret);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("CHATVERSE_JWT_SECRET must contain a Base64-encoded key.");
        }
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("CHATVERSE_JWT_SECRET must contain at least 32 random bytes encoded in Base64.");
        }
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String username){
        return Jwts.builder()
        .setSubject(username)   
        .setIssuedAt(new Date()) 
        .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
        .signWith(secretKey)
        .compact(); // Build final key
    }

    public String extractUsername(String token){
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public boolean isTokenValid(String token){
        try{Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token);
                
            return true;
        }catch (JwtException | IllegalArgumentException e){
            return false;
        }
        
    }
}
