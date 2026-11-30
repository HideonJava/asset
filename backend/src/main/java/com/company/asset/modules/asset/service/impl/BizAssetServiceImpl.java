package com.company.asset.modules.asset.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.asset.common.BusinessException;
import com.company.asset.common.PageResult;
import com.company.asset.common.ResultCode;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.asset.entity.BizAssetCategory;
import com.company.asset.modules.asset.mapper.BizAssetCategoryMapper;
import com.company.asset.modules.asset.mapper.BizAssetMapper;
import com.company.asset.modules.asset.service.BizAssetService;
import com.company.asset.modules.status.service.AssetStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BizAssetServiceImpl extends ServiceImpl<BizAssetMapper, BizAsset> implements BizAssetService {

    private final BizAssetCategoryMapper categoryMapper;
    private final AssetStatusService assetStatusService;

    @Override
    public PageResult<BizAsset> pageAssets(long current, long size, String assetCode, String assetName,
                                           Long categoryId, String status, Long locationId, Long deptId) {
        Page<BizAsset> page = page(new Page<>(current, size), new LambdaQueryWrapper<BizAsset>()
                .like(StringUtils.hasText(assetCode), BizAsset::getAssetCode, assetCode)
                .like(StringUtils.hasText(assetName), BizAsset::getAssetName, assetName)
                .eq(categoryId != null, BizAsset::getCategoryId, categoryId)
                .eq(StringUtils.hasText(status), BizAsset::getStatus, status)
                .eq(locationId != null, BizAsset::getLocationId, locationId)
                .eq(deptId != null, BizAsset::getDeptId, deptId)
                .orderByDesc(BizAsset::getId));
        return PageResult.of(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BizAsset createAsset(BizAsset asset) {
        Long cnt = lambdaQuery().eq(BizAsset::getAssetCode, asset.getAssetCode()).count();
        if (cnt != null && cnt > 0) {
            throw new BusinessException(ResultCode.ASSET_CODE_EXISTS);
        }
        if (!StringUtils.hasText(asset.getStatus())) {
            asset.setStatus("idle");
        }
        if (asset.getPurchasePrice() == null) {
            asset.setPurchasePrice(BigDecimal.ZERO);
        }
        if (asset.getAccumulatedDepreciation() == null) {
            asset.setAccumulatedDepreciation(BigDecimal.ZERO);
        }
        if (asset.getNetValue() == null) {
            asset.setNetValue(asset.getPurchasePrice());
        }
        if (!StringUtils.hasText(asset.getDepreciationMethod())) {
            asset.setDepreciationMethod("straight_line");
        }
        if (asset.getUsefulLifeMonths() == null) {
            asset.setUsefulLifeMonths(60);
        }
        if (asset.getResidualRate() == null) {
            asset.setResidualRate(new BigDecimal("0.05"));
        }
        save(asset);
        assetStatusService.changeStatus(asset.getId(), asset.getStatus(), "create", asset.getId(), "新建资产");
        return asset;
    }

    @Override
    public void updateAsset(Long id, BizAsset asset) {
        BizAsset exist = getById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.ASSET_NOT_FOUND);
        }
        asset.setId(id);
        asset.setVersion(exist.getVersion());
        updateById(asset);
    }

    @Override
    public void deleteAsset(Long id) {
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            removeByIds(ids);
        }
    }

    @Override
    public void updateImage(Long id, String imageUrl) {
        BizAsset asset = getById(id);
        if (asset == null) {
            throw new BusinessException(ResultCode.ASSET_NOT_FOUND);
        }
        asset.setImageUrl(imageUrl);
        updateById(asset);
    }

    @Override
    public void changeStatus(Long id, String status, String remark) {
        assetStatusService.changeStatus(id, status, "manual", null, remark);
    }

    @Override
    public List<Map<String, Object>> categoryTree() {
        List<BizAssetCategory> list = categoryMapper.selectList(new LambdaQueryWrapper<BizAssetCategory>()
                .orderByAsc(BizAssetCategory::getSort));
        return buildCategoryTree(list, 0L);
    }

    @Override
    public void createCategory(BizAssetCategory category) {
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        categoryMapper.insert(category);
    }

    @Override
    public void updateCategory(Long id, BizAssetCategory category) {
        category.setId(id);
        categoryMapper.updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        Long children = categoryMapper.selectCount(new LambdaQueryWrapper<BizAssetCategory>()
                .eq(BizAssetCategory::getParentId, id));
        if (children != null && children > 0) {
            throw new BusinessException("存在子类别，无法删除");
        }
        categoryMapper.deleteById(id);
    }

    private List<Map<String, Object>> buildCategoryTree(List<BizAssetCategory> list, Long parentId) {
        return list.stream()
                .filter(c -> parentId.equals(c.getParentId() == null ? 0L : c.getParentId()))
                .map(c -> {
                    Map<String, Object> node = new HashMap<>();
                    node.put("id", c.getId());
                    node.put("parentId", c.getParentId());
                    node.put("categoryCode", c.getCategoryCode());
                    node.put("categoryName", c.getCategoryName());
                    node.put("depreciationMethod", c.getDepreciationMethod());
                    node.put("usefulLifeMonths", c.getUsefulLifeMonths());
                    node.put("residualRate", c.getResidualRate());
                    node.put("sort", c.getSort());
                    node.put("status", c.getStatus());
                    List<Map<String, Object>> children = buildCategoryTree(list, c.getId());
                    if (!children.isEmpty()) {
                        node.put("children", children);
                    }
                    return node;
                }).collect(Collectors.toCollection(ArrayList::new));
    }
}
