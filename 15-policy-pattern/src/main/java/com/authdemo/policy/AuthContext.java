package com.authdemo.policy;

/** 鉴权上下文：封装用户、角色、资源、操作 */
public class AuthContext {
    private final String username;
    private final String role;
    private final String resource;
    private final String action;
    public AuthContext(String username, String role, String resource, String action) {
        this.username = username; this.role = role; this.resource = resource; this.action = action;
    }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getResource() { return resource; }
    public String getAction() { return action; }
}
