package com.company.asset.modules.status.controller;

import com.company.asset.common.Result;
import com.company.asset.modules.status.entity.BizAssetStatusLog;
import com.company.asset.modules.status.service.AssetStatusService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "资产状态")
@RestController
@RequestMapping("/api/v1/asset-status")
@RequiredArgsConstructor
public class AssetStatusController {

    private final AssetStatusService assetStatusService;

    @ApiOperation("变更资产状态")
    @PutMapping("/{assetId}")
    public Result<Void> change(@PathVariable Long assetId, @RequestBody StatusChangeRequest request) {
        assetStatusService.changeStatus(assetId, request.getToStatus(), "manual", null, request.getRemark());
        return Result.ok();
    }

    @ApiOperation("状态流水")
    @GetMapping("/{assetId}/logs")
    public Result<List<BizAssetStatusLog>> logs(@PathVariable Long assetId) {
        return Result.ok(assetStatusService.logs(assetId));
    }

    @Data
    public static class StatusChangeRequest {
        private String toStatus;
        private String remark;
    }
}
