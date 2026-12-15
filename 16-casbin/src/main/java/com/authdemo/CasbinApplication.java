package com.authdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** 项目16：Casbin 策略引擎鉴权（RBAC/ABAC） */
@SpringBootApplication
public class CasbinApplication {
    public static void main(String[] args) {
        SpringApplication.run(CasbinApplication.class, args);
    }
}
