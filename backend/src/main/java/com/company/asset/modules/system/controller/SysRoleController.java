package com.company.asset.modules.system.controller;

import com.company.asset.common.PageResult;
import com.company.asset.common.Result;
import com.company.asset.modules.system.dto.RoleSaveRequest;
import com.company.asset.modules.system.entity.SysRole;
import com.company.asset.modules.system.service.SysRoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "系统-角色管理")
@RestController
@RequestMapping("/api/v1/system/roles")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService roleService;

    @ApiOperation("角色分页")
    @GetMapping
    public Result<PageResult<SysRole>> page(@RequestParam(defaultValue = "1") long current,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String roleName) {
        return Result.ok(roleService.pageRoles(current, size, roleName));
    }

    @ApiOperation("全部角色")
    @GetMapping("/all")
    public Result<List<SysRole>> all() {
        return Result.ok(roleService.listAll());
    }

    @ApiOperation("角色详情")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        Map<String, Object> data = new HashMap<>();
        data.put("role", roleService.getById(id));
        data.put("menuIds", roleService.getMenuIds(id));
        return Result.ok(data);
    }

    @ApiOperation("新建角色")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody RoleSaveRequest request) {
        roleService.createRole(request);
        return Result.ok();
    }

    @ApiOperation("编辑角色")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody RoleSaveRequest request) {
        roleService.updateRole(id, request);
        return Result.ok();
    }

    @ApiOperation("删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.ok();
    }
}
