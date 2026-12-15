package com.authdemo.domain;

/** 域对象：文档（ACL 控制的最小单元） */
public class Document {
    private final Long id;
    private final String title;
    private final String owner;
    public Document(Long id, String title, String owner) {
        this.id = id; this.title = title; this.owner = owner;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getOwner() { return owner; }
}
