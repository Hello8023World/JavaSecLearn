package com.authdemo.interceptor;

import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.*;
import java.util.Map;

/** 拦截器：校验 Session，未登录返回 401 */
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("LOGIN_USER") == null) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":false,\"error\":\"拦截器拦截：未登录(401)\"}");
            return false;
        }
        return true;
    }
}
