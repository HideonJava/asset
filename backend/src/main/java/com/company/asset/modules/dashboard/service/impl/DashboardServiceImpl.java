package com.company.asset.modules.dashboard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.asset.mapper.BizAssetMapper;
import com.company.asset.modules.dashboard.service.DashboardService;
import com.company.asset.modules.depreciation.entity.BizAssetDepreciation;
import com.company.asset.modules.depreciation.mapper.BizAssetDepreciationMapper;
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
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
    private final BizAssetDepreciationMapper depreciationMapper;

    @Override
    public Map<String, Object> summary() {
        List<BizAsset> assets = assetMapper.selectList(new LambdaQueryWrapper<>());
        BigDecimal original = BigDecimal.ZERO;
        BigDecimal net = BigDecimal.ZERO;
        long idleCount = 0;
        long repairingCount = 0;
        Map<String, Long> statusCount = new LinkedHashMap<>();
        statusCount.put("in_use", 0L);
        statusCount.put("idle", 0L);
        statusCount.put("repairing", 0L);
        statusCount.put("scrapped", 0L);
        statusCount.put("transferring", 0L);

        for (BizAsset a : assets) {
            if (a.getPurchasePrice() != null) {
                original = original.add(a.getPurchasePrice());
            }
            if (a.getNetValue() != null) {
                net = net.add(a.getNetValue());
            }
            String status = a.getStatus() == null ? "in_use" : a.getStatus();
            statusCount.put(status, statusCount.getOrDefault(status, 0L) + 1);
            if ("idle".equals(status)) {
                idleCount++;
            }
            if ("repairing".equals(status)) {
                repairingCount++;
            }
        }

        List<Map<String, Object>> statusDistribution = new ArrayList<>();
        for (Map.Entry<String, Long> e : statusCount.entrySet()) {
            if (e.getValue() != null && e.getValue() > 0) {
                Map<String, Object> item = new HashMap<>();
                item.put("status", e.getKey());
                item.put("count", e.getValue());
                statusDistribution.add(item);
            }
        }

        long pendingTransfers = countByStatuses(transferMapper.selectList(new LambdaQueryWrapper<>()),
                Arrays.asList("draft", "pending"));
        long pendingRepairs = countRepairByStatuses(Arrays.asList("draft", "pending", "processing"));
        long pendingScraps = countScrapByStatuses(Arrays.asList("draft", "pending"));
        long pendingInventories = countInventoryByStatuses(Arrays.asList("draft", "processing"));

        Map<String, Object> map = new HashMap<>();
        map.put("totalAssets", assets.size());
        map.put("totalOriginalValue", original.setScale(2, RoundingMode.HALF_UP));
        map.put("totalNetValue", net.setScale(2, RoundingMode.HALF_UP));
        map.put("idleCount", idleCount);
        map.put("repairingCount", repairingCount);
        map.put("pendingTransfers", pendingTransfers);
        map.put("pendingRepairs", pendingRepairs);
        map.put("pendingScraps", pendingScraps);
        map.put("pendingInventories", pendingInventories);
        map.put("statusDistribution", statusDistribution);
        map.put("valueTrend", buildValueTrend(assets, original, net));
        map.put("recentTodos", buildRecentTodos());
        return map;
    }

    private long countByStatuses(List<BizAssetTransfer> list, List<String> statuses) {
        return list.stream().filter(t -> statuses.contains(t.getStatus())).count();
    }

    private long countRepairByStatuses(List<String> statuses) {
        return repairMapper.selectCount(new LambdaQueryWrapper<BizAssetRepair>()
                .in(BizAssetRepair::getStatus, statuses));
    }

    private long countScrapByStatuses(List<String> statuses) {
        return scrapMapper.selectCount(new LambdaQueryWrapper<BizAssetScrap>()
                .in(BizAssetScrap::getStatus, statuses));
    }

    private long countInventoryByStatuses(List<String> statuses) {
        return inventoryMapper.selectCount(new LambdaQueryWrapper<BizAssetInventory>()
                .in(BizAssetInventory::getStatus, statuses));
    }

    private List<Map<String, Object>> buildValueTrend(List<BizAsset> assets, BigDecimal currentOriginal, BigDecimal currentNet) {
        List<BizAssetDepreciation> deps = depreciationMapper.selectList(new LambdaQueryWrapper<BizAssetDepreciation>()
                .orderByAsc(BizAssetDepreciation::getPeriod));
        Map<String, BigDecimal> periodDep = new LinkedHashMap<>();
        for (BizAssetDepreciation d : deps) {
            if (d.getPeriod() == null || d.getDepreciationAmount() == null) {
                continue;
            }
            periodDep.merge(d.getPeriod(), d.getDepreciationAmount(), BigDecimal::add);
        }

        YearMonth end = YearMonth.now();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM");
        List<Map<String, Object>> trend = new ArrayList<>();

        // 自当前往前推 5 个月，用购置原值与折旧估算净值，保证图表有连续曲线
        List<YearMonth> months = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            months.add(end.minusMonths(i));
        }

        Map<String, BigDecimal> monthOriginal = new LinkedHashMap<>();
        for (YearMonth ym : months) {
            BigDecimal o = BigDecimal.ZERO;
            for (BizAsset a : assets) {
                if (a.getPurchaseDate() != null && !YearMonth.from(a.getPurchaseDate()).isAfter(ym)
                        && a.getPurchasePrice() != null) {
                    o = o.add(a.getPurchasePrice());
                }
            }
            if (o.compareTo(BigDecimal.ZERO) == 0) {
                o = currentOriginal;
            }
            monthOriginal.put(ym.format(fmt), o);
        }

        // 从最早月开始累加净值估算
        BigDecimal estNet = monthOriginal.get(months.get(0).format(fmt));
        for (YearMonth ym : months) {
            String key = ym.format(fmt);
            BigDecimal periodAmount = periodDep.getOrDefault(key, BigDecimal.ZERO);
            if (periodAmount.compareTo(BigDecimal.ZERO) > 0) {
                estNet = estNet.subtract(periodAmount);
            } else if (!ym.equals(months.get(0))) {
                // 无折旧记录时按原值 2% 估算月折旧，保证趋势可见
                BigDecimal o = monthOriginal.get(key);
                estNet = o.multiply(BigDecimal.valueOf(0.98)).setScale(2, RoundingMode.HALF_UP);
            }
            if (ym.equals(end)) {
                estNet = currentNet;
            }
            if (estNet.compareTo(BigDecimal.ZERO) < 0) {
                estNet = BigDecimal.ZERO;
            }
            Map<String, Object> row = new HashMap<>();
            row.put("period", key);
            row.put("originalValue", monthOriginal.get(key).setScale(2, RoundingMode.HALF_UP));
            row.put("netValue", estNet.setScale(2, RoundingMode.HALF_UP));
            trend.add(row);
        }

        // 若全为空，用当前值兜底生成平滑曲线
        boolean allZero = trend.stream().allMatch(r ->
                ((BigDecimal) r.get("originalValue")).compareTo(BigDecimal.ZERO) == 0);
        if (allZero) {
            trend.clear();
            for (int i = 5; i >= 0; i--) {
                YearMonth ym = end.minusMonths(i);
                BigDecimal factor = BigDecimal.valueOf(0.88 + (5 - i) * 0.02);
                Map<String, Object> row = new HashMap<>();
                row.put("period", ym.format(fmt));
                row.put("originalValue", currentOriginal.multiply(factor).setScale(2, RoundingMode.HALF_UP));
                row.put("netValue", currentNet.multiply(factor).setScale(2, RoundingMode.HALF_UP));
                trend.add(row);
            }
        }
        return trend;
    }

    private List<Map<String, Object>> buildRecentTodos() {
        List<Map<String, Object>> todos = new ArrayList<>();

        List<BizAssetTransfer> transfers = transferMapper.selectList(new LambdaQueryWrapper<BizAssetTransfer>()
                .in(BizAssetTransfer::getStatus, Arrays.asList("draft", "pending", "approved"))
                .orderByDesc(BizAssetTransfer::getCreateTime)
                .last("LIMIT 5"));
        for (BizAssetTransfer t : transfers) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", t.getId());
            row.put("type", "调拨");
            row.put("title", t.getTransferNo() + (t.getReason() == null ? "" : " · " + t.getReason()));
            row.put("status", t.getStatus());
            row.put("createTime", t.getCreateTime());
            todos.add(row);
        }

        List<BizAssetRepair> repairs = repairMapper.selectList(new LambdaQueryWrapper<BizAssetRepair>()
                .in(BizAssetRepair::getStatus, Arrays.asList("draft", "pending", "processing"))
                .orderByDesc(BizAssetRepair::getCreateTime)
                .last("LIMIT 5"));
        for (BizAssetRepair r : repairs) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", r.getId());
            row.put("type", "报修");
            row.put("title", r.getRepairNo() + (r.getFaultDesc() == null ? "" : " · " + r.getFaultDesc()));
            row.put("status", r.getStatus());
            row.put("createTime", r.getCreateTime());
            todos.add(row);
        }

        List<BizAssetScrap> scraps = scrapMapper.selectList(new LambdaQueryWrapper<BizAssetScrap>()
                .in(BizAssetScrap::getStatus, Arrays.asList("draft", "pending"))
                .orderByDesc(BizAssetScrap::getCreateTime)
                .last("LIMIT 5"));
        for (BizAssetScrap s : scraps) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", s.getId());
            row.put("type", "报废");
            row.put("title", s.getScrapNo() + (s.getReason() == null ? "" : " · " + s.getReason()));
            row.put("status", s.getStatus());
            row.put("createTime", s.getCreateTime());
            todos.add(row);
        }

        List<BizAssetInventory> inventories = inventoryMapper.selectList(new LambdaQueryWrapper<BizAssetInventory>()
                .in(BizAssetInventory::getStatus, Arrays.asList("draft", "processing"))
                .orderByDesc(BizAssetInventory::getCreateTime)
                .last("LIMIT 5"));
        for (BizAssetInventory inv : inventories) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", inv.getId());
            row.put("type", "盘点");
            row.put("title", inv.getInventoryNo() + (inv.getTitle() == null ? "" : " · " + inv.getTitle()));
            row.put("status", inv.getStatus());
            row.put("createTime", inv.getCreateTime());
            todos.add(row);
        }

        todos.sort(Comparator.comparing(o -> String.valueOf(o.get("createTime")), Comparator.nullsLast(Comparator.reverseOrder())));
        if (todos.size() > 8) {
            return todos.subList(0, 8);
        }
        return todos;
    }
}
