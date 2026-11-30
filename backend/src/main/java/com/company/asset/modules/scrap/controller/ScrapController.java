package com.company.asset.modules.scrap.controller;

import com.company.asset.common.PageResult;
import com.company.asset.common.Result;
import com.company.asset.modules.scrap.entity.BizAssetScrap;
import com.company.asset.modules.scrap.service.ScrapService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "资产报废")
@RestController
@RequestMapping("/api/v1/scraps")
@RequiredArgsConstructor
public class ScrapController {

    private final ScrapService scrapService;

    @ApiOperation("报废分页")
    @GetMapping
    public Result<PageResult<BizAssetScrap>> page(@RequestParam(defaultValue = "1") long current,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) String status) {
        return Result.ok(scrapService.page(current, size, status));
    }

    @GetMapping("/{id}")
    public Result<BizAssetScrap> detail(@PathVariable Long id) {
        return Result.ok(scrapService.detail(id));
    }

    @PostMapping
    public Result<BizAssetScrap> create(@RequestBody BizAssetScrap scrap) {
        return Result.ok(scrapService.create(scrap));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody BizAssetScrap scrap) {
        scrapService.update(id, scrap);
        return Result.ok();
    }

    @PostMapping("/{id}/submit")
    public Result<Void> submit(@PathVariable Long id) {
        scrapService.submit(id);
        return Result.ok();
    }

    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id, @RequestBody(required = false) RemarkReq req) {
        scrapService.approve(id, req == null ? null : req.getRemark());
        return Result.ok();
    }

    @PostMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestBody(required = false) RemarkReq req) {
        scrapService.reject(id, req == null ? null : req.getRemark());
        return Result.ok();
    }

    @PostMapping("/{id}/execute")
    public Result<Void> execute(@PathVariable Long id) {
        scrapService.execute(id);
        return Result.ok();
    }

    @PostMapping("/{id}/close")
    public Result<Void> close(@PathVariable Long id) {
        scrapService.close(id);
        return Result.ok();
    }

    @Data
    public static class RemarkReq {
        private String remark;
    }
}
