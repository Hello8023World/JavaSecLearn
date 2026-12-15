package com.authdemo.acl;

import com.authdemo.domain.Document;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.Map;

/**
 * 自定义 PermissionEvaluator：演示 ACL 域对象鉴权。
 * 规则：文档所有者拥有 READ/WRITE/DELETE；系统管理员拥有全部；
 *      审计管理员对所有文档拥有 READ；其他用户仅对自己文档有权限。
 */
@Component
public class DocumentPermissionEvaluator implements PermissionEvaluator {

    @Override
    public boolean hasPermission(Authentication auth, Object domainObject, Object permission) {
        if (!(domainObject instanceof Document) || auth == null) return false;
        Document doc = (Document) domainObject;
        String user = auth.getName();
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_SYS_ADMIN"));
        boolean isAuditor = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_AUDIT_ADMIN"));
        boolean isOwner = user.equals(doc.getOwner());
        String p = String.valueOf(permission);
        return switch (p.toUpperCase()) {
            case "READ" -> isOwner || isAdmin || isAuditor;
            case "WRITE", "DELETE" -> isOwner || isAdmin;
            default -> false;
        };
    }

    @Override
    public boolean hasPermission(Authentication auth, Serializable targetId, String targetType, Object permission) {
        // 演示数据：按 ID 查文档（模拟 DomainObject 查询）
        Map<Long, Document> docs = DocumentRepository.DOCS;
        return hasPermission(auth, docs.get(targetId), permission);
    }
}
