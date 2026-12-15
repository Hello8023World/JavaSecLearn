package com.authdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** 项目19：Keycloak 外部 IdP 鉴权（资源服务器校验 IdP 签发的 JWT） */
@SpringBootApplication
public class KeycloakApplication {
    public static void main(String[] args) {
        SpringApplication.run(KeycloakApplication.class, args);
    }
}
