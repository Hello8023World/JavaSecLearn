package com.authdemo.util;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;

/** 模拟外部 IdP（Keycloak）签发带 realm_access.roles 的 JWT */
@Component
public class IdpTokenService {
    public String issue(String username, String role) {
        try {
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .subject(username)
                    .issuer("http://localhost:8080/realms/auth-demo") // Keycloak realm 地址
                    .claim("realm_access", Map.of("roles", List.of(role)))
                    .issueTime(new Date())
                    .expirationTime(new Date(System.currentTimeMillis() + 7200_000))
                    .build();
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            jwt.sign(new MACSigner("keycloak-demo-realm-signing-key-external-idp-2026".getBytes(StandardCharsets.UTF_8)));
            return jwt.serialize();
        } catch (JOSEException e) { throw new RuntimeException(e); }
    }
}
