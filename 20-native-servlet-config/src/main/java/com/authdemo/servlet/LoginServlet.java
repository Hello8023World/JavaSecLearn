package com.authdemo.servlet;

import com.authdemo.util.DbUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 原生 Servlet 登录/退出，用 @WebServlet 注册（无 @Bean）。
 * 登录路径取自配置文件 auth.login.path，这里映射的 URL 与配置保持一致。
 */
@WebServlet(name = "configLoginServlet",
        urlPatterns = {"/api/login", "/api/logout"})
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String[] info = DbUtil.login(username, password);

        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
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

    /** GET /api/logout 退出并销毁 Session */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write("{\"success\":true,\"msg\":\"已退出登录\"}");
    }
}
