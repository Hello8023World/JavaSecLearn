package com.authdemo.servlet;

import com.authdemo.config.AuthRuleConfig;
import com.authdemo.config.AuthRuleConfig.Rule;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** 公开接口：回显当前生效的鉴权配置，便于验证"改配置不改代码"。 */
@WebServlet(name = "configQueryServlet", urlPatterns = "/api/config")
public class ConfigServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        StringBuilder rules = new StringBuilder("[");
        List<Rule> list = AuthRuleConfig.rules();
        for (int i = 0; i < list.size(); i++) {
            Rule r = list.get(i);
            if (i > 0) {
                rules.append(',');
            }
            rules.append(String.format("{\"pattern\":\"%s\",\"roles\":\"%s\"}",
                    r.getPattern(), String.join(",", r.getRoles())));
        }
        rules.append(']');

        StringBuilder pub = new StringBuilder("[");
        List<String> paths = AuthRuleConfig.publicPaths();
        for (int i = 0; i < paths.size(); i++) {
            if (i > 0) {
                pub.append(',');
            }
            pub.append('"').append(paths.get(i)).append('"');
        }
        pub.append(']');

        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(String.format(
                "{\"success\":true,\"loginPath\":\"%s\",\"logoutPath\":\"%s\","
                        + "\"defaultAction\":\"%s\",\"publicPaths\":%s,\"rules\":%s}",
                AuthRuleConfig.loginPath(), AuthRuleConfig.logoutPath(),
                AuthRuleConfig.defaultAllow() ? "allow" : "deny", pub, rules));
    }
}
