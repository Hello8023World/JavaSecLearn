package com.authdemo;

import com.authdemo.filter.AuthFilter;
import com.authdemo.servlet.LoginServlet;
import com.authdemo.servlet.ProfileServlet;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;

/**
 * 项目1：原生 Servlet + Filter + Session 鉴权
 * 不使用任何安全框架，仅用 Servlet 规范原生 API。
 */
@SpringBootApplication
public class NativeAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(NativeAuthApplication.class, args);
    }

    /** 注册登录 Servlet */
    @Bean
    public ServletRegistrationBean<LoginServlet> loginServlet() {
        return new ServletRegistrationBean<>(new LoginServlet(), "/api/login", "/api/logout");
    }

    /** 注册受保护资源 Servlet */
    @Bean
    public ServletRegistrationBean<ProfileServlet> profileServlet() {
        return new ServletRegistrationBean<>(new ProfileServlet(), "/api/profile");
    }

    /** 注册鉴权过滤器：拦截 /api/profile */
    @Bean
    public FilterRegistrationBean<AuthFilter> authFilter() {
        FilterRegistrationBean<AuthFilter> bean = new FilterRegistrationBean<>(new AuthFilter());
        bean.addUrlPatterns("/api/profile");
        return bean;
    }
}
