package com.company.asset.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.company.asset.common.PageResult;
import com.company.asset.modules.system.dto.RoleSaveRequest;
import com.company.asset.modules.system.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {

    PageResult<SysRole> pageRoles(long current, long size, String roleName);

    void createRole(RoleSaveRequest request);

    void updateRole(Long id, RoleSaveRequest request);

    void deleteRole(Long id);

    List<Long> getMenuIds(Long roleId);

    List<SysRole> listAll();
}
