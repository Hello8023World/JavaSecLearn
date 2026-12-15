package com.authdemo.security;

import java.security.Permission;

/**
 * 自定义 Permission 检查器：演示 SecurityManager 基于 Permission 的沙箱鉴权思想。
 * 说明：JDK 17 中 SecurityManager 已废弃（JEP 411），默认禁用全局安装，
 * 因为全局安装会拦截应用自身的 socket/文件/线程操作。本演示仅展示其
 * checkPermission 决策逻辑，不实际安装到 JVM（可通过 JVM 参数 -Djava.security.manager=allow 自行实验）。
 */
public class AuthSecurityManager extends SecurityManager {
    private String currentRole = "NORMAL_USER";

    public void setCurrentRole(String role) { this.currentRole = role; }
    public String getCurrentRole() { return currentRole; }

    /** 纯逻辑判断：给定权限名，当前角色是否被允许 */
    public boolean isPermissionAllowed(String permName) {
        if ("SYS_ADMIN".equals(currentRole)) return true;
        if ("exitVM".equals(permName) || (permName != null && permName.endsWith(".exe"))) return false;
        return true;
    }

    /** 直接调用父类检查（不依赖全局安装） */
    public boolean checkExitAllowed(int status) {
        try { checkExit(status); return true; }
        catch (SecurityException e) { return false; }
    }

    @Override
    public void checkPermission(Permission perm) {
        if ("SYS_ADMIN".equals(currentRole)) return;
        String name = perm.getName();
        if ("exitVM".equals(name) || (name != null && name.endsWith(".exe"))) {
            throw new SecurityException("拒绝访问：" + name);
        }
    }

    @Override
    public void checkExit(int status) {
        if (!"SYS_ADMIN".equals(currentRole)) throw new SecurityException("普通角色禁止 System.exit");
    }
}
