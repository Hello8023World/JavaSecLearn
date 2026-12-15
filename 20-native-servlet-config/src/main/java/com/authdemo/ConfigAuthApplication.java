package com.authdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;

/**
 * 项目20：原生 Servlet + 配置文件驱动鉴权。
 *
 * 与项目1的关键区别：
 * 1) Servlet / Filter 使用 Servlet 规范注解 @WebServlet / @WebFilter 注册，
 *    由 @ServletComponentScan 扫描，而不是在代码里写 @Bean；
 * 2) URL -> 角色的映射全部写在 classpath:auth-rules.properties，
 *    也可以用 -Dauth.config.file=xxx.properties 或环境变量 AUTH_CONFIG_FILE 覆盖，
 *    改规则无需改 Java 代码、无需重新编译。
 */
@SpringBootApplication
@ServletComponentScan(basePackages = "com.authdemo")
public class ConfigAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigAuthApplication.class, args);
    }
}
