package com.company.asset.modules.code.controller;

import com.company.asset.common.PageResult;
import com.company.asset.common.Result;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.code.dto.BatchCodeRequest;
import com.company.asset.modules.code.dto.BindCodeRequest;
import com.company.asset.modules.code.dto.QuickRegisterRequest;
import com.company.asset.modules.code.entity.BizAssetCodeBatch;
import com.company.asset.modules.code.service.AssetCodeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@Api(tags = "资产编码")
@RestController
@RequestMapping("/api/v1/asset-codes")
@RequiredArgsConstructor
public class AssetCodeController {

    private final AssetCodeService assetCodeService;

    @ApiOperation("绑定条码/RFID")
    @PostMapping("/bind")
    public Result<Void> bind(@Valid @RequestBody BindCodeRequest request) {
        assetCodeService.bind(request);
        return Result.ok();
    }

    @ApiOperation("创建批量编码")
    @PostMapping("/batch")
    public Result<BizAssetCodeBatch> createBatch(@Valid @RequestBody BatchCodeRequest request) {
        return Result.ok(assetCodeService.createBatch(request));
    }

    @ApiOperation("批量任务列表")
    @GetMapping("/batch")
    public Result<PageResult<BizAssetCodeBatch>> batchPage(@RequestParam(defaultValue = "1") long current,
                                                           @RequestParam(defaultValue = "10") long size) {
        return Result.ok(assetCodeService.pageBatch(current, size));
    }

    @ApiOperation("生成打印数据")
    @PostMapping("/batch/{id}/print")
    public Result<List<Map<String, Object>>> print(@PathVariable Long id) {
        return Result.ok(assetCodeService.printData(id));
    }

    @ApiOperation("扫码快速登记")
    @PostMapping("/quick-register")
    public Result<BizAsset> quickRegister(@Valid @RequestBody QuickRegisterRequest request) {
        return Result.ok(assetCodeService.quickRegister(request));
    }
}
