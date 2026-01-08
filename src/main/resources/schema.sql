-- 创建数据库
CREATE DATABASE IF NOT EXISTS product_ops CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE product_ops;

-- 租户表
CREATE TABLE IF NOT EXISTS tenants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '租户ID',
    name VARCHAR(255) NOT NULL COMMENT '租户名称',
    company_name VARCHAR(255) COMMENT '公司名称',
    contact_person VARCHAR(100) COMMENT '联系人',
    contact_email VARCHAR(320) COMMENT '联系邮箱',
    contact_phone VARCHAR(50) COMMENT '联系电话',
    status ENUM('active', 'inactive', 'suspended') DEFAULT 'active' NOT NULL COMMENT '租户状态',
    current_version VARCHAR(50) DEFAULT 'v1.0.0' COMMENT '当前版本',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    KEY idx_status (status),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户表';

-- 租户功能开关表
CREATE TABLE IF NOT EXISTS tenant_features (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '功能开关ID',
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    feature_name VARCHAR(100) NOT NULL COMMENT '功能名称',
    feature_key VARCHAR(100) NOT NULL COMMENT '功能标识',
    enabled TINYINT DEFAULT 0 NOT NULL COMMENT '是否启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    UNIQUE KEY uk_tenant_feature (tenant_id, feature_key),
    KEY idx_tenant_id (tenant_id),
    CONSTRAINT fk_tenant_features FOREIGN KEY (tenant_id) REFERENCES tenants(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户功能开关表';

-- 租户版本表
CREATE TABLE IF NOT EXISTS tenant_versions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '版本ID',
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    version VARCHAR(50) NOT NULL COMMENT '版本号',
    description TEXT COMMENT '版本描述',
    activated_at TIMESTAMP NULL COMMENT '激活时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    KEY idx_tenant_id (tenant_id),
    KEY idx_created_at (created_at),
    CONSTRAINT fk_tenant_versions FOREIGN KEY (tenant_id) REFERENCES tenants(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租户版本表';

-- 资源消耗记录表
CREATE TABLE IF NOT EXISTS resource_usage (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    resource_type VARCHAR(100) NOT NULL COMMENT '资源类型',
    resource_name VARCHAR(255) NOT NULL COMMENT '资源名称',
    quantity DECIMAL(10, 2) NOT NULL COMMENT '数量',
    unit VARCHAR(50) NOT NULL COMMENT '单位',
    cost DECIMAL(10, 2) COMMENT '成本',
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    KEY idx_tenant_id (tenant_id),
    KEY idx_resource_type (resource_type),
    KEY idx_recorded_at (recorded_at),
    CONSTRAINT fk_resource_usage FOREIGN KEY (tenant_id) REFERENCES tenants(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源消耗记录表';

-- 创建索引以提高查询性能
CREATE INDEX idx_tenants_name ON tenants(name);
CREATE INDEX idx_tenants_company ON tenants(company_name);
CREATE INDEX idx_tenants_email ON tenants(contact_email);
