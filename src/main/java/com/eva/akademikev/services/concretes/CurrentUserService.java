package com.eva.akademikev.services.concretes;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpServletRequest;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CurrentUserService {
    private final JwtService jwtService;
    private final HttpServletRequest request;

    private String getToken() {
        // Önce SecurityContext'ten almayı dene
        String token = jwtService.getTokenFromContext();
        if (token != null) {
            return token;
        }
        // SecurityContext'ten alınamadıysa header'dan al
        String authHeader = request.getHeader("Authorization");
        return jwtService.extractTokenFromHeader(authHeader);
    }

    public UUID getCurrentUserId() {
        return jwtService.getCurrentUserId();
    }

    public String getCurrentUserRole() {
        return jwtService.getCurrentUserRole();
    }
}
