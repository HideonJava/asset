package com.company.asset.modules.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.asset.common.JwtUtils;
import com.company.asset.modules.auth.dto.LoginRequest;
import com.company.asset.modules.system.entity.SysMenu;
import com.company.asset.modules.system.entity.SysUserRole;
import com.company.asset.modules.system.mapper.SysMenuMapper;
import com.company.asset.modules.system.mapper.SysUserRoleMapper;
import com.company.asset.modules.system.service.impl.SysMenuServiceImpl;
import com.company.asset.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final SysUserRoleMapper userRoleMapper;
    private final SysMenuMapper menuMapper;

    @Override
    public Map<String, Object> login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        String token = jwtUtils.generateToken(loginUser.getUserId(), loginUser.getUsername());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("tokenType", "Bearer");
        return data;
    }

    @Override
    public Map<String, Object> info() {
        LoginUser loginUser = (LoginUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<Long> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, loginUser.getUserId()))
                .stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        List<SysMenu> menus = roleIds.isEmpty()
                ? java.util.Collections.emptyList()
                : menuMapper.selectMenusByRoleIds(roleIds);
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", loginUser.getUserId());
        userInfo.put("username", loginUser.getUsername());
        userInfo.put("realName", loginUser.getUser().getRealName());
        userInfo.put("deptId", loginUser.getUser().getDeptId());
        userInfo.put("roles", loginUser.getRoles());
        userInfo.put("permissions", loginUser.getPermissions());
        Map<String, Object> data = new HashMap<>();
        data.put("user", userInfo);
        data.put("menus", SysMenuServiceImpl.buildTree(menus, 0L));
        return data;
    }

    @Override
    public void logout() {
        SecurityContextHolder.clearContext();
    }
}
