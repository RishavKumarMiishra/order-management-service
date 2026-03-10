package com.oms.security;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    private final String secret = "ThisIsMySuperSecretKeyForOderManagementSystem123!";
    private final Key key = Keys.hmacShaKeyFor(secret.getBytes());
    private final long Expiration_Time = 1000*60*15;

    public Claims extractClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build.parseClaimsJws(token).getBody();
    }

    public boolean validateToken(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
