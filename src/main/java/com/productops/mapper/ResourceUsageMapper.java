package com.productops.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.productops.entity.ResourceUsage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 资源消耗记录Mapper接口
 */
@Mapper
public interface ResourceUsageMapper extends BaseMapper<ResourceUsage> {
}
