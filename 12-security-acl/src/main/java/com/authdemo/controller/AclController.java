package com.authdemo.controller;

import com.authdemo.acl.DocumentRepository;
import com.authdemo.domain.Document;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AclController {

    @GetMapping("/profile")
    public Map<String, Object> profile() {
        return Map.of("success", true, "method", "Spring Security ACL 域对象鉴权",
                "docs", DocumentRepository.DOCS.values().stream().map(d -> Map.of("id", d.getId(), "title", d.getTitle(), "owner", d.getOwner())).toList());
    }

    /** ACL：按域对象ID + 权限判定 hasPermission(targetId, targetType, permission) */
    @PreAuthorize("hasPermission(#id, 'Document', 'READ')")
    @GetMapping("/document/{id}")
    public Map<String, Object> read(@PathVariable Long id) {
        Document d = DocumentRepository.DOCS.get(id);
        return Map.of("success", true, "title", d.getTitle(), "owner", d.getOwner(),
                "method", "ACL hasPermission READ");
    }

    @PreAuthorize("hasPermission(#id, 'Document', 'WRITE')")
    @PutMapping("/document/{id}")
    public Map<String, Object> write(@PathVariable Long id) {
        Document d = DocumentRepository.DOCS.get(id);
        return Map.of("success", true, "title", d.getTitle(), "method", "ACL hasPermission WRITE");
    }
}
