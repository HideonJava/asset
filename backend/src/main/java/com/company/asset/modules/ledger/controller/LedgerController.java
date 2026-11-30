package com.company.asset.modules.ledger.controller;

import com.company.asset.common.PageResult;
import com.company.asset.common.Result;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.ledger.service.LedgerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "资产台账")
@RestController
@RequestMapping("/api/v1/ledger")
@RequiredArgsConstructor
public class LedgerController {

    private final LedgerService ledgerService;

    @ApiOperation("多维查询")
    @GetMapping("/assets")
    public Result<PageResult<BizAsset>> assets(@RequestParam(defaultValue = "1") long current,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String assetCode,
                                               @RequestParam(required = false) String assetName,
                                               @RequestParam(required = false) Long categoryId,
                                               @RequestParam(required = false) String status,
                                               @RequestParam(required = false) Long locationId,
                                               @RequestParam(required = false) Long deptId) {
        return Result.ok(ledgerService.queryAssets(current, size, assetCode, assetName, categoryId, status, locationId, deptId));
    }

    @ApiOperation("价值统计")
    @GetMapping("/value-stats")
    public Result<Map<String, Object>> valueStats() {
        return Result.ok(ledgerService.valueStats());
    }

    @ApiOperation("使用情况分析")
    @GetMapping("/usage-analysis")
    public Result<Map<String, Object>> usageAnalysis() {
        return Result.ok(ledgerService.usageAnalysis());
    }
}
