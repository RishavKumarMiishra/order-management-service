package com.oms.Util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private final String secret = "ThisIsMySuperSecretKeyForOderManagementSystem123!";
    private final Key key = Keys.hmacShaKeyFor(secret.getBytes());
    private final long Expiration_Time = 1000*60*15;

    public String generateToken(String userName, String role) {
        return Jwts.builder()
                .setSubject(userName)
                .claim("role", "ROLE_" + role.toUpperCase())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+Expiration_Time))
                .signWith(key)
                .compact();
    }
}
