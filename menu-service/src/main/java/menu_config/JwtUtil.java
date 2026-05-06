package menu_config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    private final String SECRET = "mysecretkeymysecretkeymysecretkey12345";
    private final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    private final long EXPIRATION = 1000 * 60 * 60;

    // 🔐 USER TOKEN
    public String generateUserToken(Long userId) {

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject("USER")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // 🔐 VENDOR TOKEN
    public String generateVendorToken(Long vendorId) {

        Map<String, Object> claims = new HashMap<>();
        claims.put("vendorId", vendorId);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject("VENDOR")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // ✅ FIXED USER ID EXTRACTION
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

    // ✅ FIXED VENDOR ID EXTRACTION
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

    // COMMON
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}