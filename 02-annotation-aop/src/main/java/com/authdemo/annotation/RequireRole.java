package com.authdemo.annotation;

import java.lang.annotation.*;

/** 自定义鉴权注解：标注方法允许访问的角色编码 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    /** 允许的角色编码，如 SYS_ADMIN；留空表示只需登录 */
    String[] value() default {};
}
