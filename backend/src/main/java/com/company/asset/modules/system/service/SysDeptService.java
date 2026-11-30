package com.company.asset.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.company.asset.modules.system.entity.SysDept;

import java.util.List;
import java.util.Map;

public interface SysDeptService extends IService<SysDept> {

    List<Map<String, Object>> tree();

    void createDept(SysDept dept);

    void updateDept(Long id, SysDept dept);

    void deleteDept(Long id);
}
