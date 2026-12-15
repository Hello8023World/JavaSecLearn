package com.authdemo.exception;

import org.apache.shiro.authz.AuthorizationException;
import org.apache.shiro.authz.UnauthenticatedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/** 捕获 Shiro 注解鉴权异常，返回规范 JSON 状态码 */
@RestControllerAdvice
public class ShiroExceptionHandler {

    @ExceptionHandler(UnauthenticatedException.class)
    public Map<String, Object> handleUnauth(UnauthenticatedException e, HttpServletResponse resp) {
        resp.setStatus(401);
        return Map.of("success", false, "error", "未登录(401)");
    }

    @ExceptionHandler(AuthorizationException.class)
    public Map<String, Object> handleAuthz(AuthorizationException e, HttpServletResponse resp) {
        resp.setStatus(403);
        return Map.of("success", false, "error", "Shiro 注解鉴权：角色不足(403)");
    }
}
