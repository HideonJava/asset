package com.company.asset.modules.depreciation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.asset.common.BusinessException;
import com.company.asset.common.PageResult;
import com.company.asset.common.ResultCode;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.asset.mapper.BizAssetMapper;
import com.company.asset.modules.depreciation.entity.BizAssetDepreciation;
import com.company.asset.modules.depreciation.mapper.BizAssetDepreciationMapper;
import com.company.asset.modules.depreciation.service.DepreciationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DepreciationServiceImpl implements DepreciationService {

    private final BizAssetMapper assetMapper;
    private final BizAssetDepreciationMapper depreciationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> run(String period) {
        if (!StringUtils.hasText(period)) {
            throw new BusinessException("折旧期间不能为空，格式 yyyy-MM");
        }
        List<BizAsset> assets = assetMapper.selectList(new LambdaQueryWrapper<BizAsset>()
                .in(BizAsset::getStatus, Arrays.asList("in_use", "idle")));
        int success = 0;
        int skipped = 0;
        for (BizAsset asset : assets) {
            Long exists = depreciationMapper.selectCount(new LambdaQueryWrapper<BizAssetDepreciation>()
                    .eq(BizAssetDepreciation::getAssetId, asset.getId())
                    .eq(BizAssetDepreciation::getPeriod, period));
            if (exists != null && exists > 0) {
                skipped++;
                continue;
            }
            BigDecimal amount = calcMonthly(asset);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                skipped++;
                continue;
            }
            BigDecimal purchase = asset.getPurchasePrice() == null ? BigDecimal.ZERO : asset.getPurchasePrice();
            BigDecimal residualRate = asset.getResidualRate() == null ? BigDecimal.ZERO : asset.getResidualRate();
            BigDecimal residual = purchase.multiply(residualRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal maxDep = purchase.subtract(residual);
            BigDecimal accumulated = asset.getAccumulatedDepreciation() == null ? BigDecimal.ZERO : asset.getAccumulatedDepreciation();
            BigDecimal remain = maxDep.subtract(accumulated);
            if (remain.compareTo(BigDecimal.ZERO) <= 0) {
                skipped++;
                continue;
            }
            if (amount.compareTo(remain) > 0) {
                amount = remain;
            }
            BigDecimal newAccumulated = accumulated.add(amount);
            BigDecimal netValue = purchase.subtract(newAccumulated).setScale(2, RoundingMode.HALF_UP);

            BizAssetDepreciation dep = new BizAssetDepreciation();
            dep.setAssetId(asset.getId());
            dep.setPeriod(period);
            dep.setMethod("straight_line");
            dep.setOriginalValue(purchase);
            dep.setDepreciationAmount(amount);
            dep.setAccumulated(newAccumulated);
            dep.setNetValue(netValue);
            dep.setStatus("done");
            depreciationMapper.insert(dep);

            asset.setAccumulatedDepreciation(newAccumulated);
            asset.setNetValue(netValue);
            assetMapper.updateById(asset);
            success++;
        }
        Map<String, Object> result = new HashMap<>();
        result.put("period", period);
        result.put("success", success);
        result.put("skipped", skipped);
        return result;
    }

    /**
     * 直线法月折旧额 = (原值 - 残值) / 使用月数
     */
    private BigDecimal calcMonthly(BizAsset asset) {
        BigDecimal purchase = asset.getPurchasePrice() == null ? BigDecimal.ZERO : asset.getPurchasePrice();
        BigDecimal residualRate = asset.getResidualRate() == null ? BigDecimal.ZERO : asset.getResidualRate();
        Integer months = asset.getUsefulLifeMonths();
        if (months == null || months <= 0 || purchase.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal residual = purchase.multiply(residualRate);
        return purchase.subtract(residual).divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
    }

    @Override
    public PageResult<BizAssetDepreciation> page(long current, long size, String period, Long assetId) {
        Page<BizAssetDepreciation> page = depreciationMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<BizAssetDepreciation>()
                        .eq(StringUtils.hasText(period), BizAssetDepreciation::getPeriod, period)
                        .eq(assetId != null, BizAssetDepreciation::getAssetId, assetId)
                        .orderByDesc(BizAssetDepreciation::getId));
        return PageResult.of(page);
    }

    @Override
    public PageResult<BizAssetDepreciation> byAsset(Long assetId, long current, long size) {
        return page(current, size, null, assetId);
    }
}
