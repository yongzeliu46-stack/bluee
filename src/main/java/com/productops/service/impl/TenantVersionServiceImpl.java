package com.productops.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.productops.entity.Tenant;
import com.productops.entity.TenantVersion;
import com.productops.mapper.TenantMapper;
import com.productops.mapper.TenantVersionMapper;
import com.productops.service.TenantVersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 租户版本Service实现类
 */
@Service
@RequiredArgsConstructor
public class TenantVersionServiceImpl extends ServiceImpl<TenantVersionMapper, TenantVersion> implements TenantVersionService {

    private final TenantVersionMapper tenantVersionMapper;
    private final TenantMapper tenantMapper;

    @Override
    public List<TenantVersion> getVersionsByTenantId(Long tenantId) {
        LambdaQueryWrapper<TenantVersion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TenantVersion::getTenantId, tenantId)
                .orderByDesc(TenantVersion::getCreatedAt);
        return this.list(queryWrapper);
    }

    @Override
    @Transactional
    public Long createVersion(Long tenantId, String version, String description, LocalDateTime activatedAt) {
        TenantVersion tenantVersion = TenantVersion.builder()
                .tenantId(tenantId)
                .version(version)
                .description(description)
                .activatedAt(activatedAt)
                .build();

        this.save(tenantVersion);

        // 如果激活了此版本，更新租户的当前版本
        if (Objects.nonNull(activatedAt)) {
            Tenant tenant = tenantMapper.selectById(tenantId);
            if (Objects.nonNull(tenant)) {
                tenant.setCurrentVersion(version);
                tenantMapper.updateById(tenant);
            }
        }

        return tenantVersion.getId();
    }

    @Override
    @Transactional
    public void activateVersion(Long versionId) {
        TenantVersion version = this.getById(versionId);
        if (Objects.isNull(version)) {
            throw new RuntimeException("版本不存在");
        }

        version.setActivatedAt(LocalDateTime.now());
        this.updateById(version);

        // 更新租户的当前版本
        Tenant tenant = tenantMapper.selectById(version.getTenantId());
        if (Objects.nonNull(tenant)) {
            tenant.setCurrentVersion(version.getVersion());
            tenantMapper.updateById(tenant);
        }
    }

    @Override
    public TenantVersion getActiveVersion(Long tenantId) {
        LambdaQueryWrapper<TenantVersion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TenantVersion::getTenantId, tenantId)
                .isNotNull(TenantVersion::getActivatedAt)
                .orderByDesc(TenantVersion::getActivatedAt)
                .last("LIMIT 1");
        return this.getOne(queryWrapper);
    }
}
