package com.company.asset.modules.system.controller;

import com.company.asset.common.Result;
import com.company.asset.modules.system.entity.SysMenu;
import com.company.asset.modules.system.service.SysMenuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Api(tags = "系统-菜单管理")
@RestController
@RequestMapping("/api/v1/system/menus")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService menuService;

    @ApiOperation("菜单树")
    @GetMapping
    public Result<List<Map<String, Object>>> tree() {
        return Result.ok(menuService.tree());
    }

    @ApiOperation("菜单详情")
    @GetMapping("/{id}")
    public Result<SysMenu> detail(@PathVariable Long id) {
        return Result.ok(menuService.getById(id));
    }

    @ApiOperation("新建菜单")
    @PostMapping
    public Result<Void> create(@RequestBody SysMenu menu) {
        menuService.createMenu(menu);
        return Result.ok();
    }

    @ApiOperation("编辑菜单")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysMenu menu) {
        menuService.updateMenu(id, menu);
        return Result.ok();
    }

    @ApiOperation("删除菜单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.deleteMenu(id);
        return Result.ok();
    }
}
