package com.authdemo.servlet;

import com.authdemo.util.DbUtil;
import javax.servlet.http.*;
import java.io.IOException;

/** 受保护资源：从 Session 读取当前用户与角色。 */
public class ProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        String username = (String) session.getAttribute("LOGIN_USER");
        String realName = (String) session.getAttribute("REAL_NAME");
        String role = (String) session.getAttribute("ROLE_CODE");
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(String.format(
                "{\"success\":true,\"username\":\"%s\",\"realName\":\"%s\",\"role\":\"%s\",\"roleName\":\"%s\",\"method\":\"原生 Servlet + Filter + Session\"}",
                username, realName, role, DbUtil.roleName(role)));
    }
}
