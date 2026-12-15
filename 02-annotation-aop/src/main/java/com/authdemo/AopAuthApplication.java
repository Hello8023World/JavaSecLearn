package com.authdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** 项目2：自定义注解 @RequireRole + Spring AOP 实现方法级鉴权 */
@SpringBootApplication
public class AopAuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(AopAuthApplication.class, args);
    }
}
