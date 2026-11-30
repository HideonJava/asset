package com.company.asset.modules.repair.service;

import com.company.asset.common.PageResult;
import com.company.asset.modules.repair.entity.BizAssetRepair;

public interface RepairService {

    PageResult<BizAssetRepair> page(long current, long size, String status);

    BizAssetRepair detail(Long id);

    BizAssetRepair create(BizAssetRepair repair);

    void update(Long id, BizAssetRepair repair);

    void submit(Long id);

    void approve(Long id, String remark);

    void reject(Long id, String remark);

    void execute(Long id, String resultDesc, java.math.BigDecimal cost);

    void close(Long id);
}
