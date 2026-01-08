package com.productops.controller;

import com.productops.entity.ResourceUsage;
import com.productops.entity.Tenant;
import com.productops.dto.ResourceStatsDTO;
import com.productops.service.TenantService;
import com.productops.service.ResourceUsageService;
import com.productops.utils.ExportUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 数据导出Controller
 */
@RestController
@RequestMapping("/export")
@RequiredArgsConstructor
@Tag(name = "数据导出", description = "导出租户和资源数据")
public class ExportController {

    private final TenantService tenantService;
    private final ResourceUsageService resourceUsageService;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 导出租户列表为CSV
     */
    @GetMapping("/tenants/csv")
    @Operation(summary = "导出租户列表为CSV")
    public void exportTenantsCSV(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            HttpServletResponse response) throws IOException {

        Object pageData = tenantService.listTenants(1, 10000, search, status);
        List<Tenant> tenants = extractTenants(pageData);

        List<String> headers = Arrays.asList("ID", "租户名称", "公司名称", "联系人", "邮箱", "电话", "状态", "当前版本", "创建时间");
        List<List<String>> data = convertTenantData(tenants);

        ExportUtils.exportToCSV(response, "租户列表_" + System.currentTimeMillis() + ".csv", headers, data);
    }

    /**
     * 导出租户列表为Excel
     */
    @GetMapping("/tenants/excel")
    @Operation(summary = "导出租户列表为Excel")
    public void exportTenantsExcel(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            HttpServletResponse response) throws IOException {

        Object pageData = tenantService.listTenants(1, 10000, search, status);
        List<Tenant> tenants = extractTenants(pageData);

        List<String> headers = Arrays.asList("ID", "租户名称", "公司名称", "联系人", "邮箱", "电话", "状态", "当前版本", "创建时间");
        List<List<String>> data = convertTenantData(tenants);

        ExportUtils.exportToExcel(response, "租户列表_" + System.currentTimeMillis() + ".xlsx", headers, data);
    }

    /**
     * 导出资源统计为CSV
     */
    @GetMapping("/resources/csv")
    @Operation(summary = "导出资源统计为CSV")
    public void exportResourcesCSV(
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate,
            HttpServletResponse response) throws IOException {

        List<ResourceStatsDTO> stats = resourceUsageService.getResourceStats(startDate, endDate);

        List<String> headers = Arrays.asList("租户ID", "租户名称", "资源类型", "资源名称", "总数量", "单位", "总成本", "记录数");
        List<List<String>> data = convertResourceStatsData(stats);

        ExportUtils.exportToCSV(response, "资源统计_" + System.currentTimeMillis() + ".csv", headers, data);
    }

    /**
     * 导出资源统计为Excel
     */
    @GetMapping("/resources/excel")
    @Operation(summary = "导出资源统计为Excel")
    public void exportResourcesExcel(
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate,
            HttpServletResponse response) throws IOException {

        List<ResourceStatsDTO> stats = resourceUsageService.getResourceStats(startDate, endDate);

        List<String> headers = Arrays.asList("租户ID", "租户名称", "资源类型", "资源名称", "总数量", "单位", "总成本", "记录数");
        List<List<String>> data = convertResourceStatsData(stats);

        ExportUtils.exportToExcel(response, "资源统计_" + System.currentTimeMillis() + ".xlsx", headers, data);
    }

    /**
     * 导出租户资源使用为CSV
     */
    @GetMapping("/tenant-resources/csv/{tenantId}")
    @Operation(summary = "导出租户资源使用为CSV")
    public void exportTenantResourcesCSV(
            @PathVariable Long tenantId,
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate,
            HttpServletResponse response) throws IOException {

        List<ResourceStatsDTO> stats = resourceUsageService.getTenantResourceStats(tenantId, startDate, endDate);

        List<String> headers = Arrays.asList("资源类型", "资源名称", "总数量", "单位", "总成本", "记录数");
        List<List<String>> data = convertTenantResourceData(stats);

        ExportUtils.exportToCSV(response, "租户资源统计_" + System.currentTimeMillis() + ".csv", headers, data);
    }

    /**
     * 导出租户资源使用为Excel
     */
    @GetMapping("/tenant-resources/excel/{tenantId}")
    @Operation(summary = "导出租户资源使用为Excel")
    public void exportTenantResourcesExcel(
            @PathVariable Long tenantId,
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate,
            HttpServletResponse response) throws IOException {

        List<ResourceStatsDTO> stats = resourceUsageService.getTenantResourceStats(tenantId, startDate, endDate);

        List<String> headers = Arrays.asList("资源类型", "资源名称", "总数量", "单位", "总成本", "记录数");
        List<List<String>> data = convertTenantResourceData(stats);

        ExportUtils.exportToExcel(response, "租户资源统计_" + System.currentTimeMillis() + ".xlsx", headers, data);
    }

    // Helper methods

    @SuppressWarnings("unchecked")
    private List<Tenant> extractTenants(Object pageData) {
        if (pageData instanceof com.baomidou.mybatisplus.extension.plugins.pagination.Page) {
            return ((com.baomidou.mybatisplus.extension.plugins.pagination.Page<Tenant>) pageData).getRecords();
        }
        return new ArrayList<>();
    }

    private List<List<String>> convertTenantData(List<Tenant> tenants) {
        List<List<String>> data = new ArrayList<>();
        for (Tenant tenant : tenants) {
            List<String> row = Arrays.asList(
                    String.valueOf(tenant.getId()),
                    tenant.getName(),
                    tenant.getCompanyName() != null ? tenant.getCompanyName() : "",
                    tenant.getContactPerson() != null ? tenant.getContactPerson() : "",
                    tenant.getContactEmail() != null ? tenant.getContactEmail() : "",
                    tenant.getContactPhone() != null ? tenant.getContactPhone() : "",
                    tenant.getStatus(),
                    tenant.getCurrentVersion(),
                    tenant.getCreatedAt().format(DATE_FORMATTER)
            );
            data.add(row);
        }
        return data;
    }

    private List<List<String>> convertResourceStatsData(List<ResourceStatsDTO> stats) {
        List<List<String>> data = new ArrayList<>();
        for (ResourceStatsDTO stat : stats) {
            List<String> row = Arrays.asList(
                    String.valueOf(stat.getTenantId()),
                    stat.getTenantName(),
                    stat.getResourceType(),
                    stat.getResourceName(),
                    stat.getTotalQuantity().toString(),
                    stat.getUnit(),
                    stat.getTotalCost().toString(),
                    String.valueOf(stat.getRecordCount())
            );
            data.add(row);
        }
        return data;
    }

    private List<List<String>> convertTenantResourceData(List<ResourceStatsDTO> stats) {
        List<List<String>> data = new ArrayList<>();
        for (ResourceStatsDTO stat : stats) {
            List<String> row = Arrays.asList(
                    stat.getResourceType(),
                    stat.getResourceName(),
                    stat.getTotalQuantity().toString(),
                    stat.getUnit(),
                    stat.getTotalCost().toString(),
                    String.valueOf(stat.getRecordCount())
            );
            data.add(row);
        }
        return data;
    }
}
