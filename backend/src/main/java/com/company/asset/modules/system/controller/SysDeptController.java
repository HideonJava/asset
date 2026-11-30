package com.company.asset.modules.system.controller;

import com.company.asset.common.Result;
import com.company.asset.modules.system.entity.SysDept;
import com.company.asset.modules.system.service.SysDeptService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Api(tags = "系统-部门管理")
@RestController
@RequestMapping("/api/v1/system/depts")
@RequiredArgsConstructor
public class SysDeptController {

    private final SysDeptService deptService;

    @ApiOperation("部门树")
    @GetMapping
    public Result<List<Map<String, Object>>> tree() {
        return Result.ok(deptService.tree());
    }

    @ApiOperation("部门详情")
    @GetMapping("/{id}")
    public Result<SysDept> detail(@PathVariable Long id) {
        return Result.ok(deptService.getById(id));
    }

    @ApiOperation("新建部门")
    @PostMapping
    public Result<Void> create(@RequestBody SysDept dept) {
        deptService.createDept(dept);
        return Result.ok();
    }

    @ApiOperation("编辑部门")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysDept dept) {
        deptService.updateDept(id, dept);
        return Result.ok();
    }

    @ApiOperation("删除部门")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        deptService.deleteDept(id);
        return Result.ok();
    }
}
