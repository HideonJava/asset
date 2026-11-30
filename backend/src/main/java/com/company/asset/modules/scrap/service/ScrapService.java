package com.company.asset.modules.scrap.service;

import com.company.asset.common.PageResult;
import com.company.asset.modules.scrap.entity.BizAssetScrap;

public interface ScrapService {

    PageResult<BizAssetScrap> page(long current, long size, String status);

    BizAssetScrap detail(Long id);

    BizAssetScrap create(BizAssetScrap scrap);

    void update(Long id, BizAssetScrap scrap);

    void submit(Long id);

    void approve(Long id, String remark);

    void reject(Long id, String remark);

    void execute(Long id);

    void close(Long id);
}
