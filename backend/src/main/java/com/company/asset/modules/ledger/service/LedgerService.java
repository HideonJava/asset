package com.company.asset.modules.ledger.service;

import com.company.asset.common.PageResult;
import com.company.asset.modules.asset.entity.BizAsset;

import java.util.Map;

public interface LedgerService {

    PageResult<BizAsset> queryAssets(long current, long size, String assetCode, String assetName,
                                     Long categoryId, String status, Long locationId, Long deptId);

    Map<String, Object> valueStats();

    Map<String, Object> usageAnalysis();
}
