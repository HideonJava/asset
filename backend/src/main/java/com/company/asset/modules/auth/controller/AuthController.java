package com.company.asset.modules.auth.controller;

import com.company.asset.common.Result;
import com.company.asset.modules.auth.dto.LoginRequest;
import com.company.asset.modules.auth.service.AuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@Api(tags = "认证")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @ApiOperation("登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request));
    }

    @ApiOperation("当前用户信息")
    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        return Result.ok(authService.info());
    }

    @ApiOperation("登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.ok();
    }
}
