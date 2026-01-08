package com.productops.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 租户DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantDTO {

    private Long id;

    private String name;

    private String companyName;

    private String contactPerson;

    private String contactEmail;

    private String contactPhone;

    private String status;

    private String currentVersion;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

/**
 * 租户创建/更新请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class TenantCreateUpdateDTO {

    private String name;

    private String companyName;

    private String contactPerson;

    private String contactEmail;

    private String contactPhone;

    private String status;

    private String currentVersion;
}

/**
 * 租户分页查询请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class TenantQueryDTO {

    private Integer page;

    private Integer pageSize;

    private String search;

    private String status;
}
