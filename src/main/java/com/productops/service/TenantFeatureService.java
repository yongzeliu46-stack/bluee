package com.productops.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.productops.entity.TenantFeature;

import java.util.List;

/**
 * 租户功能开关Service接口
 */
public interface TenantFeatureService extends IService<TenantFeature> {

    /**
     * 获取租户的所有功能
     */
    List<TenantFeature> getFeaturesByTenantId(Long tenantId);

    /**
     * 为租户添加或更新功能
     */
    void upsertFeature(Long tenantId, String featureName, String featureKey, Integer enabled);

    /**
     * 切换功能开关状态
     */
    void toggleFeature(Long tenantId, String featureKey, Integer enabled);

    /**
     * 删除租户的功能
     */
    void deleteFeature(Long tenantId, String featureKey);
}
