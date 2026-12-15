package com.authdemo.config;

import com.authdemo.realm.AuthRealm;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.realm.Realm;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.filter.authc.FormAuthenticationFilter;
import org.apache.shiro.web.util.WebUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.Filter;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class ShiroConfig {

    @Bean public Realm realm() { return new AuthRealm(); }

    public static class RestAuthFilter extends FormAuthenticationFilter {
        @Override protected boolean onAccessDenied(ServletRequest req, ServletResponse resp) throws Exception {
            HttpServletResponse r = WebUtils.toHttp(resp);
            r.setStatus(401); r.setContentType("application/json;charset=UTF-8");
            r.getWriter().write("{\"success\":false,\"error\":\"未登录(401)\"}");
            return false;
        }
    }

    @Bean("shiroFilterFactoryBean")
    public ShiroFilterFactoryBean shiroFilter(SecurityManager sm) {
        ShiroFilterFactoryBean bean = new ShiroFilterFactoryBean();
        bean.setSecurityManager(sm);
        Map<String, Filter> filters = new LinkedHashMap<>();
        filters.put("authc", new RestAuthFilter());
        bean.setFilters(filters);
        Map<String, String> chain = new LinkedHashMap<>();
        chain.put("/api/login", "anon");
        chain.put("/api/logout", "anon");
        chain.put("/index.html", "anon");
        chain.put("/api/**", "authc");
        chain.put("/**", "anon");
        bean.setFilterChainDefinitionMap(chain);
        return bean;
    }
}
