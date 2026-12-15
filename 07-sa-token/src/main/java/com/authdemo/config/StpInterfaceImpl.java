package com.authdemo.config;

import cn.dev33.satoken.stp.StpInterface;
import com.authdemo.util.DbUtil;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Sa-Token 权限数据源：从数据库按账号加载角色与权限 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT p.perm_code FROM sys_user u " +
                "JOIN sys_role_permission rp ON u.role_code=rp.role_code " +
                "JOIN sys_permission p ON rp.perm_code=p.perm_code WHERE u.username=?";
        try (Connection c = DbUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, (String) loginId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(rs.getString(1));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT role_code FROM sys_user WHERE username=?";
        try (Connection c = DbUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, (String) loginId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) list.add(rs.getString(1));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}
