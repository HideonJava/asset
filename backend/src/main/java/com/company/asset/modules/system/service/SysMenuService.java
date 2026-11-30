package com.company.asset.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.company.asset.modules.system.entity.SysMenu;

import java.util.List;
import java.util.Map;

public interface SysMenuService extends IService<SysMenu> {

    List<Map<String, Object>> tree();

    void createMenu(SysMenu menu);

    void updateMenu(Long id, SysMenu menu);

    void deleteMenu(Long id);
}
