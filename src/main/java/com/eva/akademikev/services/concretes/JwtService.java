package com.eva.akademikev.services.concretes;

import com.eva.akademikev.dataAccess.abstracts.TokenDao;
import com.eva.akademikev.types.response.UserResponseDto;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.UUID;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class JwtService {
    @Value("${spring.security.jwt.secret-key}")
    private String SECRET_KEY;
    @Value("${spring.application.base-url}")
    private String iss;
    @Value("${frontend.base.url}")
    private String aud;
    private final TokenDao tokenDao;

    public String extractTokenFromHeader(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return null;
    }
    public String findEmail(String token) {
        return exportToken(token, Claims::getSubject);
    }

    private <T> T exportToken(String token, Function<Claims,T> claimsTFunction) {
        final Claims claims = Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claimsTFunction.apply(claims);
    }

    private Key getKey() {
        byte[] key = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(key);
    }

    public boolean tokenControl(String jwt, UserDetails userDetails) {
        final String email = findEmail(jwt);
        return(email.equals(userDetails.getUsername()) && !exportToken(jwt,Claims::getExpiration).before(new Date()) && tokenDao.findByToken(jwt).isEmpty());

    }

    public String generateToken(UserResponseDto user) {
        return Jwts.builder()
                .setClaims(new HashMap<>())
                .setSubject(user.getEmail())
                .claim("userID",user.getId())
                .claim("nickName",user.getNickName())
                .claim("firstName",user.getFirstName())
                .claim("lastName",user.getLastName())
                .claim("email",user.getEmail())
                .claim("role","ROLE_"+user.getRole())
                .setIssuer(iss)
                .setAudience(aud)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis()+24 * 60 * 60 * 1000))
                .setId(UUID.randomUUID().toString())
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    public String getCurrentUserRole() {
        String token = getTokenFromContext();
        if (token != null) {
            String roleWithPrefix = exportToken(token, claims -> claims.get("role", String.class));
            return roleWithPrefix != null ? roleWithPrefix.replace("ROLE_", "") : null;
        }
        return null;
    }

    public UUID getCurrentUserId() {
        String token = getTokenFromContext();
        if (token != null) {
            Object userIdObj = exportToken(token, claims -> claims.get("userID"));
            if (userIdObj != null) {
                return UUID.fromString(userIdObj.toString());
            }
        }
        return null;
    }

    public String getTokenFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return (String) authentication.getCredentials();
        }
        return null;
    }
}
