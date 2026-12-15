package com.authdemo.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/** 捕获 Sa-Token 异常，返回规范 JSON 状态码 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotLoginException.class)
    public Map<String, Object> handleNotLogin(NotLoginException e, HttpServletResponse resp) {
        resp.setStatus(401);
        return Map.of("success", false, "code", 401, "error", "未登录或Token无效(401)");
    }

    @ExceptionHandler({NotRoleException.class, NotPermissionException.class})
    public Map<String, Object> handleNoAuth(Exception e, HttpServletResponse resp) {
        resp.setStatus(403);
        return Map.of("success", false, "code", 403, "error", "角色/权限不足(403)");
    }
}
