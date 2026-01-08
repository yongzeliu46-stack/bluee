package com.productops.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.productops.entity.Tenant;
import com.productops.dto.TenantDTO;

import java.util.List;

/**
 * 租户Service接口
 */
public interface TenantService extends IService<Tenant> {

    /**
     * 分页查询租户
     */
    Object listTenants(Integer page, Integer pageSize, String search, String status);

    /**
     * 获取租户详情
     */
    TenantDTO getTenantDetail(Long id);

    /**
     * 创建租户
     */
    Long createTenant(TenantDTO dto);

    /**
     * 更新租户
     */
    void updateTenant(Long id, TenantDTO dto);

    /**
     * 删除租户
     */
    void deleteTenant(Long id);
}
