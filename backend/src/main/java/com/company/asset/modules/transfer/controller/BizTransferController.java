package com.company.asset.modules.transfer.controller;

import com.company.asset.common.PageResult;
import com.company.asset.common.Result;
import com.company.asset.modules.transfer.entity.BizAssetTransfer;
import com.company.asset.modules.transfer.service.BizTransferService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "资产调拨")
@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class BizTransferController {

    private final BizTransferService transferService;

    @ApiOperation("调拨分页")
    @GetMapping
    public Result<PageResult<BizAssetTransfer>> page(@RequestParam(defaultValue = "1") long current,
                                                     @RequestParam(defaultValue = "10") long size,
                                                     @RequestParam(required = false) String status) {
        return Result.ok(transferService.page(current, size, status));
    }

    @ApiOperation("调拨详情")
    @GetMapping("/{id}")
    public Result<BizAssetTransfer> detail(@PathVariable Long id) {
        return Result.ok(transferService.detail(id));
    }

    @ApiOperation("创建调拨")
    @PostMapping
    public Result<BizAssetTransfer> create(@RequestBody BizAssetTransfer transfer) {
        return Result.ok(transferService.create(transfer));
    }

    @ApiOperation("编辑调拨")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody BizAssetTransfer transfer) {
        transferService.update(id, transfer);
        return Result.ok();
    }

    @ApiOperation("提交审批")
    @PostMapping("/{id}/submit")
    public Result<Void> submit(@PathVariable Long id) {
        transferService.submit(id);
        return Result.ok();
    }

    @ApiOperation("审批通过")
    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id, @RequestBody(required = false) RemarkRequest request) {
        transferService.approve(id, request == null ? null : request.getRemark());
        return Result.ok();
    }

    @ApiOperation("驳回")
    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestBody(required = false) RemarkRequest request) {
        transferService.reject(id, request == null ? null : request.getRemark());
        return Result.ok();
    }

    @ApiOperation("执行调拨")
    @PostMapping("/{id}/execute")
    public Result<Void> execute(@PathVariable Long id) {
        transferService.execute(id);
        return Result.ok();
    }

    @Data
    public static class RemarkRequest {
        private String remark;
    }
}
