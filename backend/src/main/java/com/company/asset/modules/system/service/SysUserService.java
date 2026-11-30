package com.company.asset.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.company.asset.common.PageResult;
import com.company.asset.modules.system.dto.UserSaveRequest;
import com.company.asset.modules.system.entity.SysUser;

import java.util.List;

public interface SysUserService extends IService<SysUser> {

    PageResult<SysUser> pageUsers(long current, long size, String username, Integer status);

    void createUser(UserSaveRequest request);

    void updateUser(Long id, UserSaveRequest request);

    void deleteUser(Long id);

    List<Long> getRoleIds(Long userId);
}
