package com.productops.controller;

import com.productops.dto.ApiResponse;
import com.productops.entity.ResourceUsage;
import com.productops.dto.ResourceStatsDTO;
import com.productops.service.ResourceUsageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 资源消耗管理Controller
 */
@RestController
@RequestMapping("/resources")
@RequiredArgsConstructor
@Tag(name = "资源管理", description = "资源消耗记录和统计")
public class ResourceUsageController {

    private final ResourceUsageService resourceUsageService;

    /**
     * 获取租户的资源使用记录
     */
    @GetMapping("/usage/{tenantId}")
    @Operation(summary = "获取租户资源使用记录")
    public ApiResponse<List<ResourceUsage>> getUsage(
            @PathVariable Long tenantId,
            @RequestParam(defaultValue = "100") int limit) {
        List<ResourceUsage> usages = resourceUsageService.getUsageByTenantId(tenantId, limit);
        return ApiResponse.success(usages);
    }

    /**
     * 记录资源消耗
     */
    @PostMapping("/record")
    @Operation(summary = "记录资源消耗")
    public ApiResponse<Long> recordUsage(
            @RequestParam Long tenantId,
            @RequestParam String resourceType,
            @RequestParam String resourceName,
            @RequestParam String quantity,
            @RequestParam String unit,
            @RequestParam(required = false) String cost) {
        Long recordId = resourceUsageService.recordUsage(tenantId, resourceType, resourceName, quantity, unit, cost);
        return ApiResponse.success(recordId);
    }

    /**
     * 获取资源统计数据
     */
    @GetMapping("/stats")
    @Operation(summary = "获取资源统计数据")
    public ApiResponse<List<ResourceStatsDTO>> getStats(
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {
        List<ResourceStatsDTO> stats = resourceUsageService.getResourceStats(startDate, endDate);
        return ApiResponse.success(stats);
    }

    /**
     * 获取租户的资源统计
     */
    @GetMapping("/stats/{tenantId}")
    @Operation(summary = "获取租户资源统计")
    public ApiResponse<List<ResourceStatsDTO>> getTenantStats(
            @PathVariable Long tenantId,
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {
        List<ResourceStatsDTO> stats = resourceUsageService.getTenantResourceStats(tenantId, startDate, endDate);
        return ApiResponse.success(stats);
    }
}
