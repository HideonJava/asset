package com.company.asset.modules.repair.controller;

import com.company.asset.common.PageResult;
import com.company.asset.common.Result;
import com.company.asset.modules.repair.entity.BizAssetRepair;
import com.company.asset.modules.repair.service.RepairService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Api(tags = "资产报修")
@RestController
@RequestMapping("/api/v1/repairs")
@RequiredArgsConstructor
public class RepairController {

    private final RepairService repairService;

    @GetMapping
    public Result<PageResult<BizAssetRepair>> page(@RequestParam(defaultValue = "1") long current,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) String status) {
        return Result.ok(repairService.page(current, size, status));
    }

    @GetMapping("/{id}")
    public Result<BizAssetRepair> detail(@PathVariable Long id) {
        return Result.ok(repairService.detail(id));
    }

    @PostMapping
    public Result<BizAssetRepair> create(@RequestBody BizAssetRepair repair) {
        return Result.ok(repairService.create(repair));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody BizAssetRepair repair) {
        repairService.update(id, repair);
        return Result.ok();
    }

    @PostMapping("/{id}/submit")
    public Result<Void> submit(@PathVariable Long id) {
        repairService.submit(id);
        return Result.ok();
    }

    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id, @RequestBody(required = false) RemarkReq req) {
        repairService.approve(id, req == null ? null : req.getRemark());
        return Result.ok();
    }

    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestBody(required = false) RemarkReq req) {
        repairService.reject(id, req == null ? null : req.getRemark());
        return Result.ok();
    }

    @PostMapping("/{id}/execute")
    public Result<Void> execute(@PathVariable Long id, @RequestBody(required = false) ExecuteReq req) {
        repairService.execute(id, req == null ? null : req.getResultDesc(), req == null ? null : req.getCost());
        return Result.ok();
    }

    @PostMapping("/{id}/close")
    public Result<Void> close(@PathVariable Long id) {
        repairService.close(id);
        return Result.ok();
    }

    @Data
    public static class RemarkReq { private String remark; }

    @Data
    public static class ExecuteReq {
        private String resultDesc;
        private BigDecimal cost;
    }
}
