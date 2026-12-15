package com.authdemo.jacc;

import java.security.Permission;

/** JACC 风格的容器权限：资源 + 操作 */
public class JaccPermission extends Permission {
    private final String resource;
    private final String action;
    public JaccPermission(String resource, String action) {
        super(resource + ":" + action);
        this.resource = resource; this.action = action;
    }
    public String getResource() { return resource; }
    public String getAction() { return action; }
    @Override public boolean implies(Permission p) {
        if (!(p instanceof JaccPermission)) return false;
        JaccPermission o = (JaccPermission) p;
        return resource.equals(o.resource) && action.equals(o.action);
    }
    @Override public boolean equals(Object o) {
        return o instanceof JaccPermission && getName().equals(((JaccPermission) o).getName());
    }
    @Override public int hashCode() { return getName().hashCode(); }
    @Override public String getActions() { return action; }
}
