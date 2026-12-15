package com.authdemo.filter;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

/** 原生 Filter：检查 Session 中是否存在登录用户，未登录返回 401。 */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute("LOGIN_USER");
        if (user == null) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"未登录或无权限\",\"code\":401}");
            return;
        }
        chain.doFilter(req, resp);
    }
}
