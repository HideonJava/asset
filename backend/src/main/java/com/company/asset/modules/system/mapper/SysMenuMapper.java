package com.company.asset.modules.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.asset.modules.system.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    @Select("<script>" +
            "SELECT DISTINCT m.perms FROM sys_menu m " +
            "INNER JOIN sys_role_menu rm ON m.id = rm.menu_id " +
            "WHERE m.deleted = 0 AND m.status = 1 AND m.perms IS NOT NULL AND m.perms != '' " +
            "AND rm.role_id IN " +
            "<foreach collection='roleIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            "</script>")
    List<String> selectPermsByRoleIds(@Param("roleIds") List<Long> roleIds);

    @Select("<script>" +
            "SELECT DISTINCT m.* FROM sys_menu m " +
            "INNER JOIN sys_role_menu rm ON m.id = rm.menu_id " +
            "WHERE m.deleted = 0 AND m.status = 1 AND m.visible = 1 " +
            "AND rm.role_id IN " +
            "<foreach collection='roleIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>" +
            " ORDER BY m.sort ASC" +
            "</script>")
    List<SysMenu> selectMenusByRoleIds(@Param("roleIds") List<Long> roleIds);
}
