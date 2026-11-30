package com.company.asset.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.asset.common.BusinessException;
import com.company.asset.common.ResultCode;
import com.company.asset.modules.system.entity.SysMenu;
import com.company.asset.modules.system.entity.SysRole;
import com.company.asset.modules.system.entity.SysUser;
import com.company.asset.modules.system.entity.SysUserRole;
import com.company.asset.modules.system.mapper.SysMenuMapper;
import com.company.asset.modules.system.mapper.SysRoleMapper;
import com.company.asset.modules.system.mapper.SysUserMapper;
import com.company.asset.modules.system.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final SysMenuMapper menuMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (user == null) {
            throw new UsernameNotFoundException(ResultCode.USER_NOT_FOUND.getMessage());
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }
        List<Long> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, user.getId()))
                .stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        List<String> roles = roleIds.isEmpty() ? Collections.emptyList()
                : roleMapper.selectBatchIds(roleIds).stream().map(SysRole::getRoleCode).collect(Collectors.toList());
        List<String> permissions = roleIds.isEmpty() ? Collections.emptyList()
                : menuMapper.selectPermsByRoleIds(roleIds);
        return new LoginUser(user, permissions, roles);
    }
}
