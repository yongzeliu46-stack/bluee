package com.productops.controller;

import com.productops.dto.ApiResponse;
import com.productops.entity.TenantFeature;
import com.productops.service.TenantFeatureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 租户功能开关Controller
 */
@RestController
@RequestMapping("/features")
@RequiredArgsConstructor
@Tag(name = "功能开关管理", description = "租户功能开关操作")
public class TenantFeatureController {

    private final TenantFeatureService tenantFeatureService;

    /**
     * 获取租户的所有功能
     */
    @GetMapping("/{tenantId}")
    @Operation(summary = "获取租户功能列表")
    public ApiResponse<List<TenantFeature>> getFeatures(@PathVariable Long tenantId) {
        List<TenantFeature> features = tenantFeatureService.getFeaturesByTenantId(tenantId);
        return ApiResponse.success(features);
    }

    /**
     * 添加或更新功能
     */
    @PostMapping
    @Operation(summary = "添加或更新功能")
    public ApiResponse<Void> upsertFeature(
            @RequestParam Long tenantId,
            @RequestParam String featureName,
            @RequestParam String featureKey,
            @RequestParam Integer enabled) {
        tenantFeatureService.upsertFeature(tenantId, featureName, featureKey, enabled);
        return ApiResponse.success();
    }

    /**
     * 切换功能开关
     */
    @PutMapping("/toggle")
    @Operation(summary = "切换功能开关状态")
    public ApiResponse<Void> toggleFeature(
            @RequestParam Long tenantId,
            @RequestParam String featureKey,
            @RequestParam Integer enabled) {
        tenantFeatureService.toggleFeature(tenantId, featureKey, enabled);
        return ApiResponse.success();
    }

    /**
     * 删除功能
     */
    @DeleteMapping
    @Operation(summary = "删除功能")
    public ApiResponse<Void> deleteFeature(
            @RequestParam Long tenantId,
            @RequestParam String featureKey) {
        tenantFeatureService.deleteFeature(tenantId, featureKey);
        return ApiResponse.success();
    }
}
