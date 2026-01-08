package com.productops.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.productops.entity.ResourceUsage;
import com.productops.dto.ResourceStatsDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 资源消耗Service接口
 */
public interface ResourceUsageService extends IService<ResourceUsage> {

    /**
     * 获取租户的资源使用记录
     */
    List<ResourceUsage> getUsageByTenantId(Long tenantId, int limit);

    /**
     * 记录资源消耗
     */
    Long recordUsage(Long tenantId, String resourceType, String resourceName, String quantity, String unit, String cost);

    /**
     * 获取资源统计数据
     */
    List<ResourceStatsDTO> getResourceStats(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 获取租户的资源统计
     */
    List<ResourceStatsDTO> getTenantResourceStats(Long tenantId, LocalDateTime startDate, LocalDateTime endDate);
}
