package com.productops.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.productops.entity.ResourceUsage;
import com.productops.entity.Tenant;
import com.productops.dto.ResourceStatsDTO;
import com.productops.mapper.ResourceUsageMapper;
import com.productops.mapper.TenantMapper;
import com.productops.service.ResourceUsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 资源消耗Service实现类
 */
@Service
@RequiredArgsConstructor
public class ResourceUsageServiceImpl extends ServiceImpl<ResourceUsageMapper, ResourceUsage> implements ResourceUsageService {

    private final ResourceUsageMapper resourceUsageMapper;
    private final TenantMapper tenantMapper;

    @Override
    public List<ResourceUsage> getUsageByTenantId(Long tenantId, int limit) {
        LambdaQueryWrapper<ResourceUsage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ResourceUsage::getTenantId, tenantId)
                .orderByDesc(ResourceUsage::getRecordedAt)
                .last("LIMIT " + limit);
        return this.list(queryWrapper);
    }

    @Override
    @Transactional
    public Long recordUsage(Long tenantId, String resourceType, String resourceName, String quantity, String unit, String cost) {
        ResourceUsage usage = ResourceUsage.builder()
                .tenantId(tenantId)
                .resourceType(resourceType)
                .resourceName(resourceName)
                .quantity(new BigDecimal(quantity))
                .unit(unit)
                .cost(Objects.nonNull(cost) ? new BigDecimal(cost) : null)
                .recordedAt(LocalDateTime.now())
                .build();

        this.save(usage);
        return usage.getId();
    }

    @Override
    public List<ResourceStatsDTO> getResourceStats(LocalDateTime startDate, LocalDateTime endDate) {
        LambdaQueryWrapper<ResourceUsage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.between(ResourceUsage::getRecordedAt, startDate, endDate);

        List<ResourceUsage> usages = this.list(queryWrapper);

        // 获取所有租户信息
        Map<Long, String> tenantMap = new HashMap<>();
        List<Tenant> tenants = tenantMapper.selectList(null);
        tenants.forEach(t -> tenantMap.put(t.getId(), t.getName()));

        // 按租户和资源类型分组统计
        Map<String, ResourceStatsDTO> statsMap = new HashMap<>();

        for (ResourceUsage usage : usages) {
            String key = usage.getTenantId() + "_" + usage.getResourceType();

            ResourceStatsDTO stats = statsMap.getOrDefault(key, ResourceStatsDTO.builder()
                    .tenantId(usage.getTenantId())
                    .tenantName(tenantMap.getOrDefault(usage.getTenantId(), "未知租户"))
                    .resourceType(usage.getResourceType())
                    .resourceName(usage.getResourceName())
                    .totalQuantity(BigDecimal.ZERO)
                    .totalCost(BigDecimal.ZERO)
                    .unit(usage.getUnit())
                    .recordCount(0)
                    .build());

            stats.setTotalQuantity(stats.getTotalQuantity().add(usage.getQuantity()));
            if (Objects.nonNull(usage.getCost())) {
                stats.setTotalCost(stats.getTotalCost().add(usage.getCost()));
            }
            stats.setRecordCount(stats.getRecordCount() + 1);

            statsMap.put(key, stats);
        }

        return new ArrayList<>(statsMap.values());
    }

    @Override
    public List<ResourceStatsDTO> getTenantResourceStats(Long tenantId, LocalDateTime startDate, LocalDateTime endDate) {
        LambdaQueryWrapper<ResourceUsage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ResourceUsage::getTenantId, tenantId)
                .between(ResourceUsage::getRecordedAt, startDate, endDate);

        List<ResourceUsage> usages = this.list(queryWrapper);

        Tenant tenant = tenantMapper.selectById(tenantId);
        String tenantName = Objects.nonNull(tenant) ? tenant.getName() : "未知租户";

        // 按资源类型分组统计
        Map<String, ResourceStatsDTO> statsMap = new HashMap<>();

        for (ResourceUsage usage : usages) {
            String key = usage.getResourceType();

            ResourceStatsDTO stats = statsMap.getOrDefault(key, ResourceStatsDTO.builder()
                    .tenantId(tenantId)
                    .tenantName(tenantName)
                    .resourceType(usage.getResourceType())
                    .resourceName(usage.getResourceName())
                    .totalQuantity(BigDecimal.ZERO)
                    .totalCost(BigDecimal.ZERO)
                    .unit(usage.getUnit())
                    .recordCount(0)
                    .build());

            stats.setTotalQuantity(stats.getTotalQuantity().add(usage.getQuantity()));
            if (Objects.nonNull(usage.getCost())) {
                stats.setTotalCost(stats.getTotalCost().add(usage.getCost()));
            }
            stats.setRecordCount(stats.getRecordCount() + 1);

            statsMap.put(key, stats);
        }

        return new ArrayList<>(statsMap.values());
    }
}
