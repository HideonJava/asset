package com.company.asset.modules.depreciation.controller;

import com.company.asset.common.PageResult;
import com.company.asset.common.Result;
import com.company.asset.modules.depreciation.entity.BizAssetDepreciation;
import com.company.asset.modules.depreciation.service.DepreciationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "资产折旧")
@RestController
@RequestMapping("/api/v1/depreciations")
@RequiredArgsConstructor
public class DepreciationController {

    private final DepreciationService depreciationService;

    @ApiOperation("按期间批量计提")
    @PostMapping("/run")
    public Result<Map<String, Object>> run(@RequestBody RunRequest request) {
        return Result.ok(depreciationService.run(request.getPeriod()));
    }

    @ApiOperation("折旧记录分页")
    @GetMapping
    public Result<PageResult<BizAssetDepreciation>> page(@RequestParam(defaultValue = "1") long current,
                                                        @RequestParam(defaultValue = "10") long size,
                                                        @RequestParam(required = false) String period,
                                                        @RequestParam(required = false) Long assetId) {
        return Result.ok(depreciationService.page(current, size, period, assetId));
    }

    @ApiOperation("单资产折旧明细")
    @GetMapping("/assets/{assetId}")
    public Result<PageResult<BizAssetDepreciation>> byAsset(@PathVariable Long assetId,
                                                           @RequestParam(defaultValue = "1") long current,
                                                           @RequestParam(defaultValue = "10") long size) {
        return Result.ok(depreciationService.byAsset(assetId, current, size));
    }

    @Data
    public static class RunRequest {
        private String period;
    }
}
