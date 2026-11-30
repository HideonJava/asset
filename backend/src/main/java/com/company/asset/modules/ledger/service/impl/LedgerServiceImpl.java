package com.company.asset.modules.ledger.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.asset.common.PageResult;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.asset.mapper.BizAssetMapper;
import com.company.asset.modules.asset.service.BizAssetService;
import com.company.asset.modules.ledger.service.LedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LedgerServiceImpl implements LedgerService {

    private final BizAssetService assetService;
    private final BizAssetMapper assetMapper;

    @Override
    public PageResult<BizAsset> queryAssets(long current, long size, String assetCode, String assetName,
                                            Long categoryId, String status, Long locationId, Long deptId) {
        return assetService.pageAssets(current, size, assetCode, assetName, categoryId, status, locationId, deptId);
    }

    @Override
    public Map<String, Object> valueStats() {
        List<BizAsset> assets = assetMapper.selectList(new LambdaQueryWrapper<>());
        BigDecimal original = BigDecimal.ZERO;
        BigDecimal net = BigDecimal.ZERO;
        BigDecimal accumulated = BigDecimal.ZERO;
        for (BizAsset a : assets) {
            if (a.getPurchasePrice() != null) {
                original = original.add(a.getPurchasePrice());
            }
            if (a.getNetValue() != null) {
                net = net.add(a.getNetValue());
            }
            if (a.getAccumulatedDepreciation() != null) {
                accumulated = accumulated.add(a.getAccumulatedDepreciation());
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("assetCount", assets.size());
        map.put("originalValue", original);
        map.put("netValue", net);
        map.put("accumulatedDepreciation", accumulated);
        Map<String, BigDecimal> byStatus = assets.stream().collect(Collectors.groupingBy(
                a -> a.getStatus() == null ? "unknown" : a.getStatus(),
                Collectors.mapping(a -> a.getNetValue() == null ? BigDecimal.ZERO : a.getNetValue(),
                        Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
        map.put("netValueByStatus", byStatus);
        return map;
    }

    @Override
    public Map<String, Object> usageAnalysis() {
        List<BizAsset> assets = assetMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, Long> statusCount = assets.stream().collect(Collectors.groupingBy(
                a -> a.getStatus() == null ? "unknown" : a.getStatus(), Collectors.counting()));
        Map<Long, Long> deptCount = assets.stream()
                .filter(a -> a.getDeptId() != null)
                .collect(Collectors.groupingBy(BizAsset::getDeptId, Collectors.counting()));
        Map<Long, Long> locationCount = assets.stream()
                .filter(a -> a.getLocationId() != null)
                .collect(Collectors.groupingBy(BizAsset::getLocationId, Collectors.counting()));
        Map<String, Object> map = new HashMap<>();
        map.put("statusDistribution", statusCount);
        map.put("deptDistribution", deptCount);
        map.put("locationDistribution", locationCount);
        map.put("total", assets.size());
        return map;
    }
}
