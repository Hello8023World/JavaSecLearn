package com.authdemo.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 纯配置文件驱动的鉴权规则中心：不依赖 Spring 容器，不使用 @Bean。
 *
 * 默认读取 classpath:auth-rules.properties。
 * 覆盖方式（二选一）：
 *   java -Dauth.config.file=D:/my-auth-rules.properties -jar xxx.jar
 *   set AUTH_CONFIG_FILE=D:/my-auth-rules.properties
 *
 * 配置格式：
 *   auth.login.path=/api/login
 *   auth.logout.path=/api/logout
 *   auth.public.paths=/,/index.html,/favicon.ico,/api/config
 *   auth.default.action=allow
 *   auth.rule./api/profile=*
 *   auth.rule./api/admin=SYS_ADMIN
 *   auth.rule./api/audit=AUDIT_ADMIN
 */
public final class AuthRuleConfig {

    private static final String PREFIX = "auth.rule.";

    /** 一条 URL 权限规则 */
    public static final class Rule {
        private final String pattern;
        private final Set<String> roles; // 空集合表示"任意已登录用户"

        Rule(String pattern, String roleText) {
            this.pattern = pattern;
            Set<String> set = new LinkedHashSet<>();
            for (String r : roleText.split(",")) {
                String t = r.trim();
                if (!t.isEmpty() && !"*".equals(t)) {
                    set.add(t);
                }
            }
            this.roles = set;
        }

        public String getPattern() {
            return pattern;
        }

        public Set<String> getRoles() {
            return roles;
        }

        /** 角色为空 = 只需登录；否则必须命中配置的角色编码 */
        public boolean permits(String roleCode) {
            if (roles.isEmpty()) {
                return true;
            }
            return roleCode != null && roles.contains(roleCode);
        }

        public String describe() {
            return pattern + " -> " + (roles.isEmpty() ? "*（仅需登录）" : String.join(",", roles));
        }
    }

    private static final List<Rule> RULES = new ArrayList<>();
    private static final List<String> PUBLIC_PATHS = new ArrayList<>();
    private static String loginPath = "/api/login";
    private static String logoutPath = "/api/logout";
    private static boolean defaultAllow = true;
    private static volatile boolean loaded = false;

    private AuthRuleConfig() {
    }

    /** 加载配置：classpath 默认值 + 外部文件覆盖（外部配置优先级更高） */
    public static synchronized void init() {
        if (loaded) {
            return;
        }

        Properties p = new Properties();
        try (InputStream in = AuthRuleConfig.class.getClassLoader()
                .getResourceAsStream("auth-rules.properties")) {
            if (in != null) {
                p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new IllegalStateException("读取 classpath:auth-rules.properties 失败", e);
        }

        String external = System.getProperty("auth.config.file");
        if (external == null || external.trim().isEmpty()) {
            external = System.getenv("AUTH_CONFIG_FILE");
        }
        if (external != null && !external.trim().isEmpty()) {
            File f = new File(external.trim());
            if (!f.isFile()) {
                throw new IllegalStateException("外部配置文件不存在: " + external);
            }
            try (InputStream in = new FileInputStream(f)) {
                p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new IllegalStateException("读取外部配置文件失败: " + external, e);
            }
        }

        loginPath = p.getProperty("auth.login.path", "/api/login").trim();
        logoutPath = p.getProperty("auth.logout.path", "/api/logout").trim();
        defaultAllow = "allow".equalsIgnoreCase(p.getProperty("auth.default.action", "allow").trim());

        for (String s : p.getProperty("auth.public.paths", "").split(",")) {
            String t = s.trim();
            if (!t.isEmpty()) {
                PUBLIC_PATHS.add(t);
            }
        }
        // 登录/退出接口必须公开，否则会被 /* 的鉴权过滤器拦住自己
        if (!PUBLIC_PATHS.contains(loginPath)) {
            PUBLIC_PATHS.add(loginPath);
        }
        if (!PUBLIC_PATHS.contains(logoutPath)) {
            PUBLIC_PATHS.add(logoutPath);
        }

        for (String key : p.stringPropertyNames()) {
            if (key.startsWith(PREFIX)) {
                String pattern = key.substring(PREFIX.length()).trim();
                if (!pattern.isEmpty()) {
                    RULES.add(new Rule(pattern, p.getProperty(key, "")));
                }
            }
        }
        // 最长规则优先：避免 /api/** 抢在 /api/admin 之前匹配
        RULES.sort(Comparator.comparingInt((Rule r) -> r.pattern.length()).reversed());
        loaded = true;
    }

    public static boolean isPublic(String path) {
        init();
        for (String p : PUBLIC_PATHS) {
            if (matchPath(p, path)) {
                return true;
            }
        }
        return false;
    }

    public static Rule match(String path) {
        init();
        for (Rule rule : RULES) {
            if (matchPath(rule.getPattern(), path)) {
                return rule;
            }
        }
        return null;
    }

    public static boolean defaultAllow() {
        init();
        return defaultAllow;
    }

    public static String loginPath() {
        init();
        return loginPath;
    }

    public static String logoutPath() {
        init();
        return logoutPath;
    }

    public static List<Rule> rules() {
        init();
        return Collections.unmodifiableList(RULES);
    }

    public static List<String> publicPaths() {
        init();
        return Collections.unmodifiableList(PUBLIC_PATHS);
    }

    /**
     * 路径匹配：
     * - 精确：/api/profile 匹配 /api/profile 及 /api/profile/xxx
     * - 前缀：/api/** 匹配 /api 及 /api/ 下所有路径
     * - 通配：/ *.html 这种简单 * 通配（转成正则）
     */
    private static boolean matchPath(String pattern, String path) {
        if (pattern.endsWith("/**")) {
            String prefix = pattern.substring(0, pattern.length() - 2); // 含尾部 '/'
            String base = prefix.substring(0, prefix.length() - 1);
            return path.equals(base) || path.startsWith(prefix);
        }
        if (pattern.indexOf('*') >= 0) {
            String regex = "^" + pattern.replace(".", "\\.")
                    .replace("**", ".*").replace("*", ".*") + "$";
            return Pattern.matches(regex, path);
        }
        return pattern.equals(path) || path.startsWith(pattern + "/");
    }
}
