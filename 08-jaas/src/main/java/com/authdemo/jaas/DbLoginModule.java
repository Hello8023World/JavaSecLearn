package com.authdemo.jaas;

import com.authdemo.util.DbUtil;
import javax.security.auth.*;
import javax.security.auth.callback.*;
import javax.security.auth.login.*;
import javax.security.auth.spi.LoginModule;
import java.util.Map;

/** 自定义 JAAS LoginModule：从 MySQL 认证 */
public class DbLoginModule implements LoginModule {
    private Subject subject;
    private CallbackHandler handler;
    private String username;
    private boolean succeeded = false;

    @Override
    public void initialize(Subject subject, CallbackHandler handler, Map<String, ?> shared, Map<String, ?> options) {
        this.subject = subject; this.handler = handler;
    }

    @Override
    public boolean login() throws LoginException {
        try {
            NameCallback nc = new NameCallback("user:");
            PasswordCallback pc = new PasswordCallback("password:", false);
            handler.handle(new Callback[]{nc, pc});
            username = nc.getName();
            String password = new String(pc.getPassword());
            String[] info = DbUtil.login(username, password);
            if (info == null) { succeeded = false; return false; }
            subject.getPrivateCredentials().add(info[0]); // realName 暂存
            succeeded = true;
            return true;
        } catch (Exception e) { throw new LoginException("JAAS login failed: " + e.getMessage()); }
    }

    @Override
    public boolean commit() throws LoginException {
        if (!succeeded) return false;
        String role = queryRole(username);
        subject.getPrincipals().add(new UserPrincipal(username, role));
        subject.getPrincipals().add(new RolePrincipal(role));
        return true;
    }

    @Override public boolean abort() { succeeded = false; return true; }
    @Override public boolean logout() { subject.getPrincipals().clear(); succeeded = false; return true; }

    private String queryRole(String username) {
        String sql = "SELECT role_code FROM sys_user WHERE username=?";
        try (java.sql.Connection c = DbUtil.getConnection(); java.sql.PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (java.sql.ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getString(1); }
        } catch (Exception e) { e.printStackTrace(); }
        return "";
    }
}
