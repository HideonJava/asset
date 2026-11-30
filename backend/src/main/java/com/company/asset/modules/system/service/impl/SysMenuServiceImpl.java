package com.company.asset.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.asset.common.BusinessException;
import com.company.asset.modules.system.entity.SysMenu;
import com.company.asset.modules.system.mapper.SysMenuMapper;
import com.company.asset.modules.system.service.SysMenuService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Override
    public List<Map<String, Object>> tree() {
        List<SysMenu> menus = list(new LambdaQueryWrapper<SysMenu>().orderByAsc(SysMenu::getSort));
        return buildTree(menus, 0L);
    }

    @Override
    public void createMenu(SysMenu menu) {
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        save(menu);
    }

    @Override
    public void updateMenu(Long id, SysMenu menu) {
        menu.setId(id);
        updateById(menu);
    }

    @Override
    public void deleteMenu(Long id) {
        long children = count(new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getParentId, id));
        if (children > 0) {
            throw new BusinessException("存在子菜单，无法删除");
        }
        removeById(id);
    }

    public static List<Map<String, Object>> buildTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId() == null ? 0L : m.getParentId()))
                .map(m -> {
                    Map<String, Object> node = new HashMap<>();
                    node.put("id", m.getId());
                    node.put("parentId", m.getParentId());
                    node.put("menuName", m.getMenuName());
                    node.put("menuType", m.getMenuType());
                    node.put("path", m.getPath());
                    node.put("component", m.getComponent());
                    node.put("perms", m.getPerms());
                    node.put("icon", m.getIcon());
                    node.put("sort", m.getSort());
                    node.put("visible", m.getVisible());
                    node.put("status", m.getStatus());
                    List<Map<String, Object>> children = buildTree(menus, m.getId());
                    if (!children.isEmpty()) {
                        node.put("children", children);
                    }
                    return node;
                }).collect(Collectors.toCollection(ArrayList::new));
    }
}
