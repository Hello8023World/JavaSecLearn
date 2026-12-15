package com.authdemo.aspect;

import com.authdemo.annotation.RequireRole;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;

/** 鉴权切面：解析 @RequireRole，校验 Session 中的角色。 */
@Aspect
@Component
public class AuthAspect {

    @Around("@annotation(com.authdemo.annotation.RequireRole) || @within(com.authdemo.annotation.RequireRole)")
    public Object check(ProceedingJoinPoint pjp) throws Throwable {
        // 反射获取注解：优先方法上的，其次类上的
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        Method method = sig.getMethod();
        RequireRole requireRole = method.getAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = method.getDeclaringClass().getAnnotation(RequireRole.class);
        }

        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attrs.getRequest();
        HttpSession session = request.getSession(false);
        String role = session == null ? null : (String) session.getAttribute("ROLE_CODE");

        if (role == null) {
            return Map.of("success", false, "code", 401, "error", "未登录，AOP 切面拒绝访问");
        }
        if (requireRole != null) {
            String[] allowed = requireRole.value();
            if (allowed.length > 0 && !Arrays.asList(allowed).contains(role)) {
                return Map.of("success", false, "code", 403, "error", "角色不匹配，AOP 切面拒绝访问");
            }
        }
        return pjp.proceed();
    }
}
