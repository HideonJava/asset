package com.company.asset.modules.transfer.service;

import com.company.asset.common.PageResult;
import com.company.asset.modules.transfer.entity.BizAssetTransfer;

public interface BizTransferService {

    PageResult<BizAssetTransfer> page(long current, long size, String status);

    BizAssetTransfer detail(Long id);

    BizAssetTransfer create(BizAssetTransfer transfer);

    void update(Long id, BizAssetTransfer transfer);

    void submit(Long id);

    void approve(Long id, String remark);

    void reject(Long id, String remark);

    void execute(Long id);
}
