package com.productops.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.productops.entity.TenantVersion;
import org.apache.ibatis.annotations.Mapper;

/**
 * 租户版本Mapper接口
 */
@Mapper
public interface TenantVersionMapper extends BaseMapper<TenantVersion> {
}
