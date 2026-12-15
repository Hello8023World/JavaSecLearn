package com.authdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** 项目10：JSR-250 标准注解（@RolesAllowed）鉴权 */
@SpringBootApplication
public class Jsr250Application {
    public static void main(String[] args) {
        SpringApplication.run(Jsr250Application.class, args);
    }
}
