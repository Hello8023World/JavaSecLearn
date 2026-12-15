-- ============================================================
-- Java 鉴权方式大全 - 统一演示数据库
-- MySQL 5.7 / 账户 root / 密码 123456
-- 说明：本项目仅用于鉴权方式教学演示，密码采用明文存放，
--       生产环境务必使用 BCrypt/PBKDF2 等加盐哈希。
-- ============================================================

DROP DATABASE IF EXISTS auth_demo;
CREATE DATABASE auth_demo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE auth_demo;

-- ---------------- 角色表 ----------------
CREATE TABLE sys_role (
    role_code   VARCHAR(32)  NOT NULL COMMENT '角色编码',
    role_name   VARCHAR(64)  NOT NULL COMMENT '角色名称',
    description VARCHAR(255) DEFAULT '' COMMENT '角色说明',
    PRIMARY KEY (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

INSERT INTO sys_role (role_code, role_name, description) VALUES
    ('SYS_ADMIN',      '系统管理员', '拥有系统全部权限'),
    ('AUDIT_ADMIN',    '审计管理员', '仅可查看审计日志'),
    ('SECURITY_ADMIN', '安全管理员', '负责安全策略配置'),
    ('NORMAL_USER',    '普通用户',   '仅可访问个人中心');

-- ---------------- 用户表 ----------------
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    username    VARCHAR(64)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(128) NOT NULL COMMENT '登录密码(演示明文:123456)',
    real_name   VARCHAR(64)  DEFAULT '' COMMENT '用户姓名',
    role_code   VARCHAR(32)  NOT NULL COMMENT '角色编码',
    status      TINYINT      DEFAULT 1 COMMENT '1=启用 0=禁用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_role (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

INSERT INTO sys_user (username, password, real_name, role_code, status) VALUES
    ('admin',     '123456', '系统管理员', 'SYS_ADMIN',      1),
    ('auditor',   '123456', '审计管理员', 'AUDIT_ADMIN',    1),
    ('security',  '123456', '安全管理员', 'SECURITY_ADMIN', 1),
    ('user',      '123456', '普通用户',   'NORMAL_USER',    1);

-- ---------------- 权限表 ----------------
CREATE TABLE sys_permission (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    perm_code   VARCHAR(64)  NOT NULL COMMENT '权限编码',
    perm_name   VARCHAR(64)  NOT NULL COMMENT '权限名称',
    resource    VARCHAR(128) DEFAULT '' COMMENT '可访问资源路径',
    description VARCHAR(255) DEFAULT '',
    PRIMARY KEY (id),
    UNIQUE KEY uk_perm (perm_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

INSERT INTO sys_permission (perm_code, perm_name, resource, description) VALUES
    ('SYSTEM_MANAGE',  '系统管理', '/system/**',  '系统配置与管理'),
    ('AUDIT_VIEW',     '审计查看', '/audit/**',   '审计日志查看'),
    ('SECURITY_CONFIG','安全配置', '/security/**','安全策略配置'),
    ('USER_PROFILE',   '个人中心', '/profile/**', '个人信息维护');

-- ---------------- 角色权限关联表 ----------------
CREATE TABLE sys_role_permission (
    role_code VARCHAR(32) NOT NULL,
    perm_code VARCHAR(64) NOT NULL,
    PRIMARY KEY (role_code, perm_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

INSERT INTO sys_role_permission (role_code, perm_code) VALUES
    ('SYS_ADMIN',      'SYSTEM_MANAGE'),
    ('SYS_ADMIN',      'AUDIT_VIEW'),
    ('SYS_ADMIN',      'SECURITY_CONFIG'),
    ('SYS_ADMIN',      'USER_PROFILE'),
    ('AUDIT_ADMIN',    'AUDIT_VIEW'),
    ('AUDIT_ADMIN',    'USER_PROFILE'),
    ('SECURITY_ADMIN', 'SECURITY_CONFIG'),
    ('SECURITY_ADMIN', 'USER_PROFILE'),
    ('NORMAL_USER',    'USER_PROFILE');

-- ---------------- 校验 ----------------
SELECT '=== 用户 ===' AS info;
SELECT username, real_name, role_code FROM sys_user;
SELECT '=== 角色 ===' AS info;
SELECT * FROM sys_role;
SELECT '=== 角色权限 ===' AS info;
SELECT role_code, perm_code FROM sys_role_permission ORDER BY role_code;
