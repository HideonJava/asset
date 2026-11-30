package com.company.asset.modules.system.controller;

import com.company.asset.common.PageResult;
import com.company.asset.common.Result;
import com.company.asset.modules.system.dto.UserSaveRequest;
import com.company.asset.modules.system.entity.SysUser;
import com.company.asset.modules.system.service.SysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@Api(tags = "系统-用户管理")
@RestController
@RequestMapping("/api/v1/system/users")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;

    @ApiOperation("用户分页")
    @GetMapping
    public Result<PageResult<SysUser>> page(@RequestParam(defaultValue = "1") long current,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String username,
                                            @RequestParam(required = false) Integer status) {
        return Result.ok(userService.pageUsers(current, size, username, status));
    }

    @ApiOperation("用户详情")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        SysUser user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("roleIds", userService.getRoleIds(id));
        return Result.ok(data);
    }

    @ApiOperation("新建用户")
    @PostMapping
    public Result<Void> create(@Valid @RequestBody UserSaveRequest request) {
        userService.createUser(request);
        return Result.ok();
    }

    @ApiOperation("编辑用户")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UserSaveRequest request) {
        userService.updateUser(id, request);
        return Result.ok();
    }

    @ApiOperation("删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.ok();
    }
}
