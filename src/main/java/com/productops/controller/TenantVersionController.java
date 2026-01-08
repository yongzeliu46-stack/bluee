package com.productops.controller;

import com.productops.dto.ApiResponse;
import com.productops.entity.TenantVersion;
import com.productops.service.TenantVersionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 租户版本管理Controller
 */
@RestController
@RequestMapping("/versions")
@RequiredArgsConstructor
@Tag(name = "版本管理", description = "租户版本控制操作")
public class TenantVersionController {

    private final TenantVersionService tenantVersionService;

    /**
     * 获取租户的版本列表
     */
    @GetMapping("/{tenantId}")
    @Operation(summary = "获取租户版本列表")
    public ApiResponse<List<TenantVersion>> getVersions(@PathVariable Long tenantId) {
        List<TenantVersion> versions = tenantVersionService.getVersionsByTenantId(tenantId);
        return ApiResponse.success(versions);
    }

    /**
     * 创建版本
     */
    @PostMapping
    @Operation(summary = "创建新版本")
    public ApiResponse<Long> createVersion(
            @RequestParam Long tenantId,
            @RequestParam String version,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) LocalDateTime activatedAt) {
        Long versionId = tenantVersionService.createVersion(tenantId, version, description, activatedAt);
        return ApiResponse.success(versionId);
    }

    /**
     * 激活版本
     */
    @PutMapping("/{versionId}/activate")
    @Operation(summary = "激活版本")
    public ApiResponse<Void> activateVersion(@PathVariable Long versionId) {
        tenantVersionService.activateVersion(versionId);
        return ApiResponse.success();
    }

    /**
     * 获取租户当前激活的版本
     */
    @GetMapping("/{tenantId}/active")
    @Operation(summary = "获取当前激活版本")
    public ApiResponse<TenantVersion> getActiveVersion(@PathVariable Long tenantId) {
        TenantVersion activeVersion = tenantVersionService.getActiveVersion(tenantId);
        return ApiResponse.success(activeVersion);
    }
}
