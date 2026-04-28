package com.priyanshu.tickets.util;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

public class JwtUtil {

    public static UUID parseUserId(Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null) {
            throw new IllegalArgumentException("JWT or JWT Subject cannot be null");
        }
        return UUID.fromString(jwt.getSubject());
    }
}
