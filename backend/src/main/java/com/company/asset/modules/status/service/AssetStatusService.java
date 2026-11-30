package com.company.asset.modules.status.service;

import com.company.asset.modules.status.entity.BizAssetStatusLog;

import java.util.List;

public interface AssetStatusService {

    void changeStatus(Long assetId, String toStatus, String bizType, Long bizId, String remark);

    List<BizAssetStatusLog> logs(Long assetId);
}
