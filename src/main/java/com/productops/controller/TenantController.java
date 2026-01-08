package com.productops.controller;

import com.productops.dto.ApiResponse;
import com.productops.dto.TenantDTO;
import com.productops.service.TenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 租户管理Controller
 */
@RestController
@RequestMapping("/tenants")
@RequiredArgsConstructor
@Tag(name = "租户管理", description = "租户CRUD操作")
public class TenantController {

    private final TenantService tenantService;

    /**
     * 分页查询租户列表
     */
    @GetMapping("/list")
    @Operation(summary = "分页查询租户列表", description = "支持搜索和状态筛选")
    public ApiResponse<?> listTenants(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status) {
        return ApiResponse.success(tenantService.listTenants(page, pageSize, search, status));
    }

    /**
     * 获取租户详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取租户详情")
    public ApiResponse<TenantDTO> getTenant(@PathVariable Long id) {
        return ApiResponse.success(tenantService.getTenantDetail(id));
    }

    /**
     * 创建租户
     */
    @PostMapping
    @Operation(summary = "创建租户")
    public ApiResponse<Long> createTenant(@RequestBody TenantDTO dto) {
        Long id = tenantService.createTenant(dto);
        return ApiResponse.success(id);
    }

    /**
     * 更新租户
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新租户信息")
    public ApiResponse<Void> updateTenant(@PathVariable Long id, @RequestBody TenantDTO dto) {
        tenantService.updateTenant(id, dto);
        return ApiResponse.success();
    }

    /**
     * 删除租户
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除租户")
    public ApiResponse<Void> deleteTenant(@PathVariable Long id) {
        tenantService.deleteTenant(id);
        return ApiResponse.success();
    }
}
