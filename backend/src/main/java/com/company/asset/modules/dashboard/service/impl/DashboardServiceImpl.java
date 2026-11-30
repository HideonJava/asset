package com.company.asset.modules.dashboard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.asset.mapper.BizAssetMapper;
import com.company.asset.modules.dashboard.service.DashboardService;
import com.company.asset.modules.inventory.entity.BizAssetInventory;
import com.company.asset.modules.inventory.mapper.BizAssetInventoryMapper;
import com.company.asset.modules.repair.entity.BizAssetRepair;
import com.company.asset.modules.repair.mapper.BizAssetRepairMapper;
import com.company.asset.modules.scrap.entity.BizAssetScrap;
import com.company.asset.modules.scrap.mapper.BizAssetScrapMapper;
import com.company.asset.modules.transfer.entity.BizAssetTransfer;
import com.company.asset.modules.transfer.mapper.BizAssetTransferMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final BizAssetMapper assetMapper;
    private final BizAssetTransferMapper transferMapper;
    private final BizAssetRepairMapper repairMapper;
    private final BizAssetScrapMapper scrapMapper;
    private final BizAssetInventoryMapper inventoryMapper;

    @Override
    public Map<String, Object> summary() {
        List<BizAsset> assets = assetMapper.selectList(new LambdaQueryWrapper<>());
        BigDecimal original = BigDecimal.ZERO;
        BigDecimal net = BigDecimal.ZERO;
        for (BizAsset a : assets) {
            if (a.getPurchasePrice() != null) {
                original = original.add(a.getPurchasePrice());
            }
            if (a.getNetValue() != null) {
                net = net.add(a.getNetValue());
            }
        }
        Map<String, Long> statusDist = assets.stream().collect(Collectors.groupingBy(
                a -> a.getStatus() == null ? "unknown" : a.getStatus(), Collectors.counting()));

        Long pendingTransfers = transferMapper.selectCount(new LambdaQueryWrapper<BizAssetTransfer>()
                .eq(BizAssetTransfer::getStatus, "pending"));
        Long pendingRepairs = repairMapper.selectCount(new LambdaQueryWrapper<BizAssetRepair>()
                .eq(BizAssetRepair::getStatus, "pending"));
        Long pendingScraps = scrapMapper.selectCount(new LambdaQueryWrapper<BizAssetScrap>()
                .eq(BizAssetScrap::getStatus, "pending"));
        Long processingInventory = inventoryMapper.selectCount(new LambdaQueryWrapper<BizAssetInventory>()
                .eq(BizAssetInventory::getStatus, "processing"));

        Map<String, Object> todos = new HashMap<>();
        todos.put("pendingTransfers", pendingTransfers);
        todos.put("pendingRepairs", pendingRepairs);
        todos.put("pendingScraps", pendingScraps);
        todos.put("processingInventory", processingInventory);

        Map<String, Object> map = new HashMap<>();
        map.put("assetTotal", assets.size());
        map.put("originalValue", original);
        map.put("netValue", net);
        map.put("statusDistribution", statusDist);
        map.put("todos", todos);
        return map;
    }
}
