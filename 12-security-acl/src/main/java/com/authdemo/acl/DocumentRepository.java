package com.authdemo.acl;

import com.authdemo.domain.Document;
import java.util.Map;

/** 内存中的域对象数据（演示用，真实场景来自数据库） */
public class DocumentRepository {
    public static final Map<Long, Document> DOCS = Map.of(
            1L, new Document(1L, "系统规划文档", "admin"),
            2L, new Document(2L, "审计报告", "auditor"),
            3L, new Document(3L, "个人笔记", "user")
    );
}
