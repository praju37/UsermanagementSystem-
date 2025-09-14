package com.example.usermanagement.JWT;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.example.usermanagement.Entity.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    // New method to extract userId
    public Long extractUserId(String jwtToken) {
        // Get userId as String from the token
        String userIdStr = extractClaim(jwtToken, claims -> claims.get("userId", String.class));
        // Convert to Long if not null
        return userIdStr != null ? Long.parseLong(userIdStr) : null;
    }

    // Keep this method for backward compatibility
    public String extractUsername(String jwtToken) {
        return extractClaim(jwtToken, Claims::getSubject);
    }

    private <T> T extractClaim(String jwtToken, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(jwtToken);
        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String jwtToken) {
        return Jwts
                .parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(jwtToken)
                .getPayload();
    }

    public SecretKey getSignInKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    public String generateToken(User userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, User userDetails) {
        // Assuming your UserDetails implementation has a getId() method
        // If not, you'll need to cast to your custom user class or adapt this accordingly
//        Long userId = getUserId(userDetails);
        
        Map<String, Object> claims = new HashMap<>(extraClaims);
        // Add userId as a claim
        claims.put("userId", userDetails.getId().toString());
        
        return Jwts
                .builder()
                .claims(claims)
                .subject(userDetails.getUsername()) // Keep username for backward compatibility
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSignInKey())
                .compact();
    }

    // Helper method to get userId from UserDetails
    private Long getUserId(UserDetails userDetails) {
        // You need to implement this method based on your UserDetails implementation
        // If your UserDetails is a custom class with getId() method:
        if (userDetails instanceof com.example.usermanagement.Entity.User) {
            return ((com.example.usermanagement.Entity.User) userDetails).getId();
        }
        throw new IllegalArgumentException("UserDetails does not contain userId");
    }

    public boolean isTokenValid(String jwtToken, UserDetails userDetails) {
        // Extract userId from token
        final Long tokenUserId = extractUserId(jwtToken);
        
        // Get userId from userDetails
        final Long userDetailsId = getUserId(userDetails);
        
        // Compare userIds and check expiration
        return (tokenUserId != null && tokenUserId.equals(userDetailsId) && !isTokenExpired(jwtToken));
    }

    private boolean isTokenExpired(String jwtToken) {
        return extractExpiration(jwtToken).before(new Date());
    }

    private Date extractExpiration(String jwtToken) {
        return extractClaim(jwtToken, Claims::getExpiration);
    }
}