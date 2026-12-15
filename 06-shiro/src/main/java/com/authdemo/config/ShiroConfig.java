package com.authdemo.config;

import com.authdemo.realm.AuthRealm;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.realm.Realm;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.filter.authc.FormAuthenticationFilter;
import org.apache.shiro.web.filter.authz.RolesAuthorizationFilter;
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

    @Bean
    public Realm realm() { return new AuthRealm(); }

    /** 未登录返回 401 JSON，而非重定向到登录页 */
    public static class RestAuthFilter extends FormAuthenticationFilter {
        @Override
        protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception {
            HttpServletResponse resp = WebUtils.toHttp(response);
            resp.setStatus(401);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"success\":false,\"error\":\"未登录(401)，Shiro 拦截\"}");
            return false;
        }
    }

    /** 角色不足返回 403 JSON */
    public static class RestRolesFilter extends RolesAuthorizationFilter {
        @Override
        protected boolean onAccessDenied(ServletRequest request, ServletResponse response) {
            HttpServletResponse resp = WebUtils.toHttp(response);
            resp.setStatus(403);
            resp.setContentType("application/json;charset=UTF-8");
            try {
                resp.getWriter().write("{\"success\":false,\"error\":\"角色不匹配(403)，Shiro 拒绝\"}");
            } catch (Exception ignored) { }
            return false;
        }
    }

    /** 注册自定义过滤器，替换默认 authc / roles */
    @Bean("shiroFilterFactoryBean")
    public ShiroFilterFactoryBean shiroFilter(SecurityManager securityManager) {
        ShiroFilterFactoryBean bean = new ShiroFilterFactoryBean();
        bean.setSecurityManager(securityManager);
        Map<String, Filter> filters = new LinkedHashMap<>();
        filters.put("authc", new RestAuthFilter());
        filters.put("roles", new RestRolesFilter());
        bean.setFilters(filters);
        // 显式设置过滤链，避免依赖 starter 的自动注入
        Map<String, String> chain = new LinkedHashMap<>();
        chain.put("/api/login", "anon");
        chain.put("/api/logout", "anon");
        chain.put("/index.html", "anon");
        chain.put("/api/system", "authc, roles[SYS_ADMIN]");
        chain.put("/api/audit", "authc, roles[SYS_ADMIN,AUDIT_ADMIN]");
        chain.put("/api/**", "authc");
        chain.put("/**", "anon");
        bean.setFilterChainDefinitionMap(chain);
        return bean;
    }
}
