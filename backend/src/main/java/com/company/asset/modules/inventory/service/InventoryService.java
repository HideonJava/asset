package com.company.asset.modules.inventory.service;

import com.company.asset.common.PageResult;
import com.company.asset.modules.inventory.dto.ScanRequest;
import com.company.asset.modules.inventory.entity.BizAssetInventory;
import com.company.asset.modules.inventory.entity.BizAssetInventoryItem;

import java.util.List;
import java.util.Map;

public interface InventoryService {

    PageResult<BizAssetInventory> page(long current, long size, String status);

    BizAssetInventory detail(Long id);

    BizAssetInventory create(BizAssetInventory inventory);

    void update(Long id, BizAssetInventory inventory);

    void delete(Long id);

    void start(Long id);

    void scan(Long id, ScanRequest request);

    Map<String, Object> diff(Long id);

    void complete(Long id);
}
