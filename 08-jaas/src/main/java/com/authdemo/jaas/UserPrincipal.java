package com.authdemo.jaas;

import java.security.Principal;

/** 用户身份 Principal */
public class UserPrincipal implements Principal {
    private final String name;
    private final String role;
    public UserPrincipal(String name, String role) { this.name = name; this.role = role; }
    public String getName() { return name; }
    public String getRole() { return role; }
}
