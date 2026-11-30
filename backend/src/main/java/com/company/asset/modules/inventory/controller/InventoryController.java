package com.company.asset.modules.inventory.controller;

import com.company.asset.common.PageResult;
import com.company.asset.common.Result;
import com.company.asset.modules.inventory.dto.ScanRequest;
import com.company.asset.modules.inventory.entity.BizAssetInventory;
import com.company.asset.modules.inventory.service.InventoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "资产盘点")
@RestController
@RequestMapping("/api/v1/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @ApiOperation("盘点分页")
    @GetMapping
    public Result<PageResult<BizAssetInventory>> page(@RequestParam(defaultValue = "1") long current,
                                                      @RequestParam(defaultValue = "10") long size,
                                                      @RequestParam(required = false) String status) {
        return Result.ok(inventoryService.page(current, size, status));
    }

    @ApiOperation("盘点详情")
    @GetMapping("/{id}")
    public Result<BizAssetInventory> detail(@PathVariable Long id) {
        return Result.ok(inventoryService.detail(id));
    }

    @ApiOperation("创建盘点")
    @PostMapping
    public Result<BizAssetInventory> create(@RequestBody BizAssetInventory inventory) {
        return Result.ok(inventoryService.create(inventory));
    }

    @ApiOperation("编辑盘点")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody BizAssetInventory inventory) {
        inventoryService.update(id, inventory);
        return Result.ok();
    }

    @ApiOperation("删除盘点")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        inventoryService.delete(id);
        return Result.ok();
    }

    @ApiOperation("开始盘点")
    @PostMapping("/{id}/start")
    public Result<Void> start(@PathVariable Long id) {
        inventoryService.start(id);
        return Result.ok();
    }

    @ApiOperation("扫码录入")
    @PostMapping("/{id}/scan")
    public Result<Void> scan(@PathVariable Long id, @RequestBody ScanRequest request) {
        inventoryService.scan(id, request);
        return Result.ok();
    }

    @ApiOperation("差异分析")
    @GetMapping("/{id}/diff")
    public Result<Map<String, Object>> diff(@PathVariable Long id) {
        return Result.ok(inventoryService.diff(id));
    }

    @ApiOperation("完成盘点")
    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        inventoryService.complete(id);
        return Result.ok();
    }
}
