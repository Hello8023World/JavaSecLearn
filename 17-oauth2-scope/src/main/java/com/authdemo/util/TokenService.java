package com.authdemo.util;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;

/** 签发带 scope 的 JWT（模拟 OAuth2 授权服务器） */
@Component
public class TokenService {

    public String issue(String username, String role) {
        String scopes = switch (role) {
            case "SYS_ADMIN" -> "system:write audit:read security:write profile:read";
            case "AUDIT_ADMIN" -> "audit:read profile:read";
            case "SECURITY_ADMIN" -> "security:write profile:read";
            default -> "profile:read";
        };
        try {
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .subject(username)
                    .claim("scope", scopes)
                    .issueTime(new Date())
                    .expirationTime(new Date(System.currentTimeMillis() + 7200_000))
                    .build();
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            jwt.sign(new MACSigner("oauth2-demo-secret-key-for-jwt-scope-validation-2026".getBytes(StandardCharsets.UTF_8)));
            return jwt.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException("签发 JWT 失败", e);
        }
    }
}
