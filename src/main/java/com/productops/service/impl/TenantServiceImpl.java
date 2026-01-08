package com.productops.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.productops.entity.Tenant;
import com.productops.dto.TenantDTO;
import com.productops.mapper.TenantMapper;
import com.productops.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * 租户Service实现类
 */
@Service
@RequiredArgsConstructor
public class TenantServiceImpl extends ServiceImpl<TenantMapper, Tenant> implements TenantService {

    private final TenantMapper tenantMapper;

    @Override
    public Object listTenants(Integer page, Integer pageSize, String search, String status) {
        page = Objects.isNull(page) || page < 1 ? 1 : page;
        pageSize = Objects.isNull(pageSize) || pageSize < 1 ? 20 : pageSize;

        LambdaQueryWrapper<Tenant> queryWrapper = new LambdaQueryWrapper<>();
        
        if (Objects.nonNull(search) && !search.isEmpty()) {
            queryWrapper.and(wrapper -> wrapper
                    .like(Tenant::getName, search)
                    .or().like(Tenant::getCompanyName, search)
                    .or().like(Tenant::getContactEmail, search));
        }

        if (Objects.nonNull(status) && !status.isEmpty()) {
            queryWrapper.eq(Tenant::getStatus, status);
        }

        queryWrapper.orderByDesc(Tenant::getCreatedAt);

        Page<Tenant> pageResult = this.page(new Page<>(page, pageSize), queryWrapper);

        return pageResult;
    }

    @Override
    public TenantDTO getTenantDetail(Long id) {
        Tenant tenant = this.getById(id);
        if (Objects.isNull(tenant)) {
            throw new RuntimeException("租户不存在");
        }

        TenantDTO dto = new TenantDTO();
        BeanUtils.copyProperties(tenant, dto);
        return dto;
    }

    @Override
    @Transactional
    public Long createTenant(TenantDTO dto) {
        Tenant tenant = new Tenant();
        BeanUtils.copyProperties(dto, tenant);
        tenant.setStatus(Objects.isNull(dto.getStatus()) ? "active" : dto.getStatus());
        tenant.setCurrentVersion(Objects.isNull(dto.getCurrentVersion()) ? "v1.0.0" : dto.getCurrentVersion());
        
        this.save(tenant);
        return tenant.getId();
    }

    @Override
    @Transactional
    public void updateTenant(Long id, TenantDTO dto) {
        Tenant tenant = this.getById(id);
        if (Objects.isNull(tenant)) {
            throw new RuntimeException("租户不存在");
        }

        BeanUtils.copyProperties(dto, tenant, "id", "createdAt");
        this.updateById(tenant);
    }

    @Override
    @Transactional
    public void deleteTenant(Long id) {
        Tenant tenant = this.getById(id);
        if (Objects.isNull(tenant)) {
            throw new RuntimeException("租户不存在");
        }

        this.removeById(id);
    }
}
