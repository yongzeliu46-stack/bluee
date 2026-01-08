package com.productops.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.productops.entity.TenantVersion;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 租户版本Service接口
 */
public interface TenantVersionService extends IService<TenantVersion> {

    /**
     * 获取租户的版本列表
     */
    List<TenantVersion> getVersionsByTenantId(Long tenantId);

    /**
     * 创建版本
     */
    Long createVersion(Long tenantId, String version, String description, LocalDateTime activatedAt);

    /**
     * 激活版本
     */
    void activateVersion(Long versionId);

    /**
     * 获取租户当前激活的版本
     */
    TenantVersion getActiveVersion(Long tenantId);
}
