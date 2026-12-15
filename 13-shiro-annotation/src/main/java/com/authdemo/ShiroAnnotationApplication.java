package com.authdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** 项目13：Apache Shiro 注解式鉴权 @RequiresRoles */
@SpringBootApplication
public class ShiroAnnotationApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShiroAnnotationApplication.class, args);
    }
}
