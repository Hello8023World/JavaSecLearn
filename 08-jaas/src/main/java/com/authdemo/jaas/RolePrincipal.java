package com.authdemo.jaas;

import java.security.Principal;

/** 角色 Principal */
public class RolePrincipal implements Principal {
    private final String role;
    public RolePrincipal(String role) { this.role = role; }
    public String getName() { return role; }
}
