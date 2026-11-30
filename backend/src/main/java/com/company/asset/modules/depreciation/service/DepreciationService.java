package com.company.asset.modules.depreciation.service;

import com.company.asset.common.PageResult;
import com.company.asset.modules.depreciation.entity.BizAssetDepreciation;

import java.util.Map;

public interface DepreciationService {

    Map<String, Object> run(String period);

    PageResult<BizAssetDepreciation> page(long current, long size, String period, Long assetId);

    PageResult<BizAssetDepreciation> byAsset(Long assetId, long current, long size);
}
