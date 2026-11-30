package com.company.asset.modules.asset.controller;

import com.company.asset.common.PageResult;
import com.company.asset.common.Result;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.asset.entity.BizAssetCategory;
import com.company.asset.modules.asset.service.BizAssetService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Api(tags = "资产档案")
@RestController
@RequestMapping("/api/v1/assets")
@RequiredArgsConstructor
public class BizAssetController {

    private final BizAssetService assetService;

    @ApiOperation("资产分页")
    @GetMapping
    public Result<PageResult<BizAsset>> page(@RequestParam(defaultValue = "1") long current,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) String assetCode,
                                             @RequestParam(required = false) String assetName,
                                             @RequestParam(required = false) Long categoryId,
                                             @RequestParam(required = false) String status,
                                             @RequestParam(required = false) Long locationId,
                                             @RequestParam(required = false) Long deptId) {
        return Result.ok(assetService.pageAssets(current, size, assetCode, assetName, categoryId, status, locationId, deptId));
    }

    @ApiOperation("资产详情")
    @GetMapping("/{id}")
    public Result<BizAsset> detail(@PathVariable Long id) {
        return Result.ok(assetService.getById(id));
    }

    @ApiOperation("新建资产")
    @PostMapping
    public Result<BizAsset> create(@RequestBody BizAsset asset) {
        return Result.ok(assetService.createAsset(asset));
    }

    @ApiOperation("编辑资产")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody BizAsset asset) {
        assetService.updateAsset(id, asset);
        return Result.ok();
    }

    @ApiOperation("删除资产")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        assetService.deleteAsset(id);
        return Result.ok();
    }

    @ApiOperation("批量删除")
    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        assetService.deleteBatch(ids);
        return Result.ok();
    }

    @ApiOperation("更新图片URL")
    @PostMapping("/{id}/image")
    public Result<Void> image(@PathVariable Long id, @RequestBody ImageRequest request) {
        assetService.updateImage(id, request.getImageUrl());
        return Result.ok();
    }

    @ApiOperation("变更状态")
    @PutMapping("/{id}/status")
    public Result<Void> status(@PathVariable Long id, @RequestBody StatusRequest request) {
        assetService.changeStatus(id, request.getStatus(), request.getRemark());
        return Result.ok();
    }

    @ApiOperation("类别树")
    @GetMapping("/categories")
    public Result<List<Map<String, Object>>> categories() {
        return Result.ok(assetService.categoryTree());
    }

    @ApiOperation("新建类别")
    @PostMapping("/categories")
    public Result<Void> createCategory(@RequestBody BizAssetCategory category) {
        assetService.createCategory(category);
        return Result.ok();
    }

    @ApiOperation("编辑类别")
    @PutMapping("/categories/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody BizAssetCategory category) {
        assetService.updateCategory(id, category);
        return Result.ok();
    }

    @ApiOperation("删除类别")
    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        assetService.deleteCategory(id);
        return Result.ok();
    }

    @Data
    public static class ImageRequest {
        private String imageUrl;
    }

    @Data
    public static class StatusRequest {
        private String status;
        private String remark;
    }
}
