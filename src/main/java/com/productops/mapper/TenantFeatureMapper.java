package com.productops.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.productops.entity.TenantFeature;
import org.apache.ibatis.annotations.Mapper;

/**
 * 租户功能开关Mapper接口
 */
@Mapper
public interface TenantFeatureMapper extends BaseMapper<TenantFeature> {
}
