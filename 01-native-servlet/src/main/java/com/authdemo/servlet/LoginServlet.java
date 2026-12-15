package com.authdemo.servlet;

import com.authdemo.util.DbUtil;
import javax.servlet.http.*;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** 原生 HttpServlet：处理登录/登出，登录成功写入 HttpSession。 */
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String[] info = DbUtil.login(username, password);
        resp.setContentType("application/json;charset=UTF-8");
        if (info != null) {
            HttpSession session = req.getSession();
            session.setAttribute("LOGIN_USER", username);
            session.setAttribute("REAL_NAME", info[0]);
            session.setAttribute("ROLE_CODE", info[1]);
            resp.getWriter().write(String.format(
                    "{\"success\":true,\"username\":\"%s\",\"realName\":\"%s\",\"role\":\"%s\",\"roleName\":\"%s\"}",
                    username, info[0], info[1], DbUtil.roleName(info[1])));
        } else {
            resp.setStatus(401);
            resp.getWriter().write("{\"success\":false,\"error\":\"账号或密码错误\"}");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"success\":true,\"msg\":\"已退出\"}");
    }
}
