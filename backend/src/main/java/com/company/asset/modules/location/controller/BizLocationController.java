package com.company.asset.modules.location.controller;

import com.company.asset.common.Result;
import com.company.asset.modules.location.entity.BizLocation;
import com.company.asset.modules.location.service.BizLocationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Api(tags = "资产位置")
@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
public class BizLocationController {

    private final BizLocationService locationService;

    @ApiOperation("位置树")
    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> tree() {
        return Result.ok(locationService.tree());
    }

    @ApiOperation("位置列表(树)")
    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        return Result.ok(locationService.tree());
    }

    @ApiOperation("位置详情")
    @GetMapping("/{id}")
    public Result<BizLocation> detail(@PathVariable Long id) {
        return Result.ok(locationService.getById(id));
    }

    @ApiOperation("新建位置")
    @PostMapping
    public Result<Void> create(@RequestBody BizLocation location) {
        locationService.createLocation(location);
        return Result.ok();
    }

    @ApiOperation("编辑位置")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody BizLocation location) {
        locationService.updateLocation(id, location);
        return Result.ok();
    }

    @ApiOperation("删除位置")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        locationService.deleteLocation(id);
        return Result.ok();
    }
}
