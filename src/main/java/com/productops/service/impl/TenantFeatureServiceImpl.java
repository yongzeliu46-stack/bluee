package com.productops.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.productops.entity.TenantFeature;
import com.productops.mapper.TenantFeatureMapper;
import com.productops.service.TenantFeatureService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 租户功能开关Service实现类
 */
@Service
@RequiredArgsConstructor
public class TenantFeatureServiceImpl extends ServiceImpl<TenantFeatureMapper, TenantFeature> implements TenantFeatureService {

    private final TenantFeatureMapper tenantFeatureMapper;

    @Override
    public List<TenantFeature> getFeaturesByTenantId(Long tenantId) {
        LambdaQueryWrapper<TenantFeature> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TenantFeature::getTenantId, tenantId)
                .orderByDesc(TenantFeature::getCreatedAt);
        return this.list(queryWrapper);
    }

    @Override
    @Transactional
    public void upsertFeature(Long tenantId, String featureName, String featureKey, Integer enabled) {
        LambdaQueryWrapper<TenantFeature> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TenantFeature::getTenantId, tenantId)
                .eq(TenantFeature::getFeatureKey, featureKey);

        TenantFeature existing = this.getOne(queryWrapper);

        if (Objects.nonNull(existing)) {
            existing.setFeatureName(featureName);
            existing.setEnabled(enabled);
            this.updateById(existing);
        } else {
            TenantFeature feature = TenantFeature.builder()
                    .tenantId(tenantId)
                    .featureName(featureName)
                    .featureKey(featureKey)
                    .enabled(enabled)
                    .build();
            this.save(feature);
        }
    }

    @Override
    @Transactional
    public void toggleFeature(Long tenantId, String featureKey, Integer enabled) {
        LambdaQueryWrapper<TenantFeature> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TenantFeature::getTenantId, tenantId)
                .eq(TenantFeature::getFeatureKey, featureKey);

        TenantFeature feature = this.getOne(queryWrapper);
        if (Objects.nonNull(feature)) {
            feature.setEnabled(enabled);
            this.updateById(feature);
        }
    }

    @Override
    @Transactional
    public void deleteFeature(Long tenantId, String featureKey) {
        LambdaQueryWrapper<TenantFeature> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TenantFeature::getTenantId, tenantId)
                .eq(TenantFeature::getFeatureKey, featureKey);
        this.remove(queryWrapper);
    }
}
