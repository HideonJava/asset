package com.company.asset.modules.code.service;

import com.company.asset.common.PageResult;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.code.dto.BatchCodeRequest;
import com.company.asset.modules.code.dto.BindCodeRequest;
import com.company.asset.modules.code.dto.QuickRegisterRequest;
import com.company.asset.modules.code.entity.BizAssetCodeBatch;

import java.util.List;
import java.util.Map;

public interface AssetCodeService {

    void bind(BindCodeRequest request);

    BizAssetCodeBatch createBatch(BatchCodeRequest request);

    PageResult<BizAssetCodeBatch> pageBatch(long current, long size);

    List<Map<String, Object>> printData(Long batchId);

    BizAsset quickRegister(QuickRegisterRequest request);
}
