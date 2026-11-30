package com.company.asset.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.asset.common.BusinessException;
import com.company.asset.modules.system.entity.SysMenu;
import com.company.asset.modules.system.mapper.SysMenuMapper;
import com.company.asset.modules.system.service.SysMenuService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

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
        return buildManageTree(menus, 0L);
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

    /** 管理端完整菜单树（含按钮） */
    public static List<Map<String, Object>> buildManageTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId() == null ? 0L : m.getParentId()))
                .map(m -> {
                    Map<String, Object> node = toManageNode(m);
                    List<Map<String, Object>> children = buildManageTree(menus, m.getId());
                    if (!children.isEmpty()) {
                        node.put("children", children);
                    }
                    return node;
                }).collect(Collectors.toCollection(ArrayList::new));
    }

    /** 兼容旧调用 */
    public static List<Map<String, Object>> buildTree(List<SysMenu> menus, Long parentId) {
        return buildNavTree(menus, parentId, "");
    }

    /**
     * 前端侧栏导航树：仅目录/菜单，字段对齐 name/path/permission/icon，路径拼成绝对路由。
     */
    public static List<Map<String, Object>> buildNavTree(List<SysMenu> menus, Long parentId, String parentPath) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId() == null ? 0L : m.getParentId()))
                .filter(m -> {
                    String type = m.getMenuType();
                    return "M".equals(type) || "C".equals(type);
                })
                .filter(m -> m.getVisible() == null || m.getVisible() == 1)
                .map(m -> {
                    String fullPath = joinPath(parentPath, m.getPath());
                    Map<String, Object> node = new HashMap<>();
                    node.put("id", m.getId());
                    node.put("parentId", m.getParentId());
                    node.put("name", m.getMenuName());
                    node.put("menuName", m.getMenuName());
                    node.put("menuType", m.getMenuType());
                    node.put("path", fullPath);
                    node.put("component", m.getComponent());
                    node.put("permission", m.getPerms());
                    node.put("perms", m.getPerms());
                    node.put("icon", m.getIcon());
                    node.put("sort", m.getSort());
                    List<Map<String, Object>> children = buildNavTree(menus, m.getId(), fullPath);
                    if (!children.isEmpty()) {
                        node.put("children", children);
                    }
                    return node;
                }).collect(Collectors.toCollection(ArrayList::new));
    }

    private static Map<String, Object> toManageNode(SysMenu m) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", m.getId());
        node.put("parentId", m.getParentId());
        node.put("name", m.getMenuName());
        node.put("menuName", m.getMenuName());
        node.put("menuType", m.getMenuType());
        node.put("path", m.getPath());
        node.put("component", m.getComponent());
        node.put("permission", m.getPerms());
        node.put("perms", m.getPerms());
        node.put("icon", m.getIcon());
        node.put("sort", m.getSort());
        node.put("visible", m.getVisible());
        node.put("status", m.getStatus());
        return node;
    }

    private static String joinPath(String parentPath, String path) {
        if (!StringUtils.hasText(path)) {
            return StringUtils.hasText(parentPath) ? parentPath : "/";
        }
        if (path.startsWith("/")) {
            return path;
        }
        if (!StringUtils.hasText(parentPath) || "/".equals(parentPath)) {
            return "/" + path;
        }
        String base = parentPath.endsWith("/") ? parentPath.substring(0, parentPath.length() - 1) : parentPath;
        return base + "/" + path;
    }
}
