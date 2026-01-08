package com.productops.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 资源统计DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResourceStatsDTO {

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 租户名称
     */
    private String tenantName;

    /**
     * 资源类型
     */
    private String resourceType;

    /**
     * 资源名称
     */
    private String resourceName;

    /**
     * 总数量
     */
    private BigDecimal totalQuantity;

    /**
     * 总成本
     */
    private BigDecimal totalCost;

    /**
     * 单位
     */
    private String unit;

    /**
     * 记录数
     */
    private Integer recordCount;
}
