package com.authdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** 项目3：Spring MVC HandlerInterceptor 实现 URL 级别鉴权 */
@SpringBootApplication
public class InterceptorAuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(InterceptorAuthApplication.class, args);
    }
}
