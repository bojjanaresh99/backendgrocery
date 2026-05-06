package subscription_service.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    private static final String SECRET = "mysecretkeymysecretkeymysecretkey12345";
    private final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    private static final long EXPIRATION = 1000 * 60 * 60; // 1 hour

    // =========================
    // ✅ USER TOKEN
    // =========================
    public String generateUserToken(Long userId) {
    	 System.out.println("JwtUtil: Generating USER token for ID: " + userId); // 🔥 DEBUG
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("role", "USER");   // 🔥 added role (important)

        return buildToken(claims, "USER");
    }

    // =========================
    // ✅ VENDOR TOKEN
    // =========================
    public String generateVendorToken(Long vendorId) {

        Map<String, Object> claims = new HashMap<>();
        claims.put("vendorId", vendorId);
        claims.put("role", "VENDOR"); // 🔥 added role

        return buildToken(claims, "VENDOR");
    }

    // =========================
    // 🔐 COMMON TOKEN CREATION
    // =========================
    private String buildToken(Map<String, Object> claims, String subject) {

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // =========================
    // 📥 EXTRACT USER ID (SAFE)
    // =========================
    public Long extractUserId(String token) {
        Claims claims = extractAllClaims(token);
        Object userId = claims.get("userId");

        if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        } else if (userId instanceof Long) {
            return (Long) userId;
        }

        return null;
    }

    // =========================
    // 📥 EXTRACT VENDOR ID (SAFE)
    // =========================
    public Long extractVendorId(String token) {
        Claims claims = extractAllClaims(token);
        Object vendorId = claims.get("vendorId");

        if (vendorId instanceof Integer) {
            return ((Integer) vendorId).longValue();
        } else if (vendorId instanceof Long) {
            return (Long) vendorId;
        }

        return null;
    }

    // =========================
    // 📥 EXTRACT ROLE (OPTIONAL)
    // =========================
    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("role", String.class);
    }

    // =========================
    // 📥 COMMON CLAIMS
    // =========================
    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // =========================
    // ✅ TOKEN VALIDATION
    // =========================
    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}