package com.company.asset.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.asset.common.BusinessException;
import com.company.asset.modules.system.entity.SysDept;
import com.company.asset.modules.system.mapper.SysDeptMapper;
import com.company.asset.modules.system.service.SysDeptService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Override
    public List<Map<String, Object>> tree() {
        List<SysDept> depts = list(new LambdaQueryWrapper<SysDept>().orderByAsc(SysDept::getSort));
        return buildTree(depts, 0L);
    }

    @Override
    public void createDept(SysDept dept) {
        if (dept.getParentId() == null) {
            dept.setParentId(0L);
        }
        save(dept);
    }

    @Override
    public void updateDept(Long id, SysDept dept) {
        dept.setId(id);
        updateById(dept);
    }

    @Override
    public void deleteDept(Long id) {
        long children = count(new LambdaQueryWrapper<SysDept>().eq(SysDept::getParentId, id));
        if (children > 0) {
            throw new BusinessException("存在子部门，无法删除");
        }
        removeById(id);
    }

    private List<Map<String, Object>> buildTree(List<SysDept> depts, Long parentId) {
        return depts.stream()
                .filter(d -> parentId.equals(d.getParentId() == null ? 0L : d.getParentId()))
                .map(d -> {
                    Map<String, Object> node = new HashMap<>();
                    node.put("id", d.getId());
                    node.put("parentId", d.getParentId());
                    node.put("deptName", d.getDeptName());
                    node.put("deptCode", d.getDeptCode());
                    node.put("sort", d.getSort());
                    node.put("leader", d.getLeader());
                    node.put("phone", d.getPhone());
                    node.put("status", d.getStatus());
                    List<Map<String, Object>> children = buildTree(depts, d.getId());
                    if (!children.isEmpty()) {
                        node.put("children", children);
                    }
                    return node;
                }).collect(Collectors.toCollection(ArrayList::new));
    }
}
