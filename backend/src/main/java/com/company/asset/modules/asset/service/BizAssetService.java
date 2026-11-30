package com.company.asset.modules.asset.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.company.asset.common.PageResult;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.asset.entity.BizAssetCategory;

import java.util.List;
import java.util.Map;

public interface BizAssetService extends IService<BizAsset> {

    PageResult<BizAsset> pageAssets(long current, long size, String assetCode, String assetName,
                                    Long categoryId, String status, Long locationId, Long deptId);

    BizAsset createAsset(BizAsset asset);

    void updateAsset(Long id, BizAsset asset);

    void deleteAsset(Long id);

    void deleteBatch(List<Long> ids);

    void updateImage(Long id, String imageUrl);

    void changeStatus(Long id, String status, String remark);

    List<Map<String, Object>> categoryTree();

    void createCategory(BizAssetCategory category);

    void updateCategory(Long id, BizAssetCategory category);

    void deleteCategory(Long id);
}
