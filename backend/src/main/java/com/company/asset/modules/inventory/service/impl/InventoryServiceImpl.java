package com.company.asset.modules.inventory.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.asset.common.BusinessException;
import com.company.asset.common.PageResult;
import com.company.asset.common.ResultCode;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.asset.mapper.BizAssetMapper;
import com.company.asset.modules.inventory.dto.ScanRequest;
import com.company.asset.modules.inventory.entity.BizAssetInventory;
import com.company.asset.modules.inventory.entity.BizAssetInventoryItem;
import com.company.asset.modules.inventory.mapper.BizAssetInventoryItemMapper;
import com.company.asset.modules.inventory.mapper.BizAssetInventoryMapper;
import com.company.asset.modules.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final BizAssetInventoryMapper inventoryMapper;
    private final BizAssetInventoryItemMapper itemMapper;
    private final BizAssetMapper assetMapper;

    @Override
    public PageResult<BizAssetInventory> page(long current, long size, String status) {
        Page<BizAssetInventory> page = inventoryMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<BizAssetInventory>()
                        .eq(StringUtils.hasText(status), BizAssetInventory::getStatus, status)
                        .orderByDesc(BizAssetInventory::getId));
        return PageResult.of(page);
    }

    @Override
    public BizAssetInventory detail(Long id) {
        BizAssetInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) {
            throw new BusinessException("盘点任务不存在");
        }
        inventory.setItems(itemMapper.selectList(new LambdaQueryWrapper<BizAssetInventoryItem>()
                .eq(BizAssetInventoryItem::getInventoryId, id)));
        return inventory;
    }

    @Override
    public BizAssetInventory create(BizAssetInventory inventory) {
        inventory.setInventoryNo("IV" + IdUtil.getSnowflakeNextIdStr());
        inventory.setStatus("draft");
        inventoryMapper.insert(inventory);
        return inventory;
    }

    @Override
    public void update(Long id, BizAssetInventory inventory) {
        BizAssetInventory exist = inventoryMapper.selectById(id);
        if (exist == null || !"draft".equals(exist.getStatus())) {
            throw new BusinessException(ResultCode.INVENTORY_STATUS_INVALID);
        }
        inventory.setId(id);
        inventory.setInventoryNo(exist.getInventoryNo());
        inventory.setStatus(exist.getStatus());
        inventoryMapper.updateById(inventory);
    }

    @Override
    public void delete(Long id) {
        BizAssetInventory exist = inventoryMapper.selectById(id);
        if (exist == null || !"draft".equals(exist.getStatus())) {
            throw new BusinessException(ResultCode.INVENTORY_STATUS_INVALID);
        }
        inventoryMapper.deleteById(id);
        itemMapper.delete(new LambdaQueryWrapper<BizAssetInventoryItem>().eq(BizAssetInventoryItem::getInventoryId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void start(Long id) {
        BizAssetInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null || !"draft".equals(inventory.getStatus())) {
            throw new BusinessException(ResultCode.INVENTORY_STATUS_INVALID);
        }
        LambdaQueryWrapper<BizAsset> wrapper = new LambdaQueryWrapper<>();
        if ("location".equals(inventory.getScopeType()) && inventory.getScopeId() != null) {
            wrapper.eq(BizAsset::getLocationId, inventory.getScopeId());
        } else if ("category".equals(inventory.getScopeType()) && inventory.getScopeId() != null) {
            wrapper.eq(BizAsset::getCategoryId, inventory.getScopeId());
        }
        List<BizAsset> assets = assetMapper.selectList(wrapper);
        for (BizAsset asset : assets) {
            BizAssetInventoryItem item = new BizAssetInventoryItem();
            item.setInventoryId(id);
            item.setAssetId(asset.getId());
            item.setAssetCode(asset.getAssetCode());
            item.setBookLocationId(asset.getLocationId());
            item.setResult("missing");
            itemMapper.insert(item);
        }
        inventory.setStatus("processing");
        inventory.setStartTime(LocalDateTime.now());
        inventoryMapper.updateById(inventory);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void scan(Long id, ScanRequest request) {
        BizAssetInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null || !"processing".equals(inventory.getStatus())) {
            throw new BusinessException(ResultCode.INVENTORY_STATUS_INVALID);
        }
        BizAsset asset = null;
        if (StringUtils.hasText(request.getAssetCode())) {
            asset = assetMapper.selectOne(new LambdaQueryWrapper<BizAsset>().eq(BizAsset::getAssetCode, request.getAssetCode()));
        } else if (StringUtils.hasText(request.getBarcode())) {
            asset = assetMapper.selectOne(new LambdaQueryWrapper<BizAsset>().eq(BizAsset::getBarcode, request.getBarcode()));
        }
        if (asset == null) {
            throw new BusinessException(ResultCode.ASSET_NOT_FOUND);
        }
        BizAssetInventoryItem item = itemMapper.selectOne(new LambdaQueryWrapper<BizAssetInventoryItem>()
                .eq(BizAssetInventoryItem::getInventoryId, id)
                .eq(BizAssetInventoryItem::getAssetId, asset.getId()));
        if (item == null) {
            item = new BizAssetInventoryItem();
            item.setInventoryId(id);
            item.setAssetId(asset.getId());
            item.setAssetCode(asset.getAssetCode());
            item.setBookLocationId(asset.getLocationId());
            item.setActualLocationId(request.getActualLocationId());
            item.setResult("profit");
            item.setScanTime(LocalDateTime.now());
            itemMapper.insert(item);
        } else {
            item.setActualLocationId(request.getActualLocationId() != null ? request.getActualLocationId() : asset.getLocationId());
            item.setScanTime(LocalDateTime.now());
            if (item.getBookLocationId() != null && item.getActualLocationId() != null
                    && !item.getBookLocationId().equals(item.getActualLocationId())) {
                item.setResult("loss");
            } else {
                item.setResult("normal");
            }
            itemMapper.updateById(item);
        }
    }

    @Override
    public Map<String, Object> diff(Long id) {
        List<BizAssetInventoryItem> items = itemMapper.selectList(new LambdaQueryWrapper<BizAssetInventoryItem>()
                .eq(BizAssetInventoryItem::getInventoryId, id));
        Map<String, Long> counts = items.stream()
                .collect(Collectors.groupingBy(i -> i.getResult() == null ? "unknown" : i.getResult(), Collectors.counting()));
        Map<String, Object> result = new HashMap<>();
        result.put("total", items.size());
        result.put("normal", counts.getOrDefault("normal", 0L));
        result.put("profit", counts.getOrDefault("profit", 0L));
        result.put("loss", counts.getOrDefault("loss", 0L));
        result.put("missing", counts.getOrDefault("missing", 0L));
        result.put("items", items);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long id) {
        BizAssetInventory inventory = inventoryMapper.selectById(id);
        if (inventory == null || !"processing".equals(inventory.getStatus())) {
            throw new BusinessException(ResultCode.INVENTORY_STATUS_INVALID);
        }
        inventory.setStatus("done");
        inventory.setEndTime(LocalDateTime.now());
        inventoryMapper.updateById(inventory);
    }
}
