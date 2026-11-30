package com.company.asset.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.asset.common.PageResult;
import com.company.asset.common.Result;
import com.company.asset.modules.system.entity.SysDictData;
import com.company.asset.modules.system.entity.SysDictType;
import com.company.asset.modules.system.mapper.SysDictDataMapper;
import com.company.asset.modules.system.mapper.SysDictTypeMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "系统-字典管理")
@RestController
@RequestMapping("/api/v1/system/dicts")
@RequiredArgsConstructor
public class SysDictController {

    private final SysDictTypeMapper dictTypeMapper;
    private final SysDictDataMapper dictDataMapper;

    @ApiOperation("字典类型分页")
    @GetMapping("/types")
    public Result<PageResult<SysDictType>> typePage(@RequestParam(defaultValue = "1") long current,
                                                    @RequestParam(defaultValue = "10") long size,
                                                    @RequestParam(required = false) String dictName) {
        Page<SysDictType> page = dictTypeMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<SysDictType>()
                        .like(StringUtils.hasText(dictName), SysDictType::getDictName, dictName)
                        .orderByDesc(SysDictType::getId));
        return Result.ok(PageResult.of(page));
    }

    @ApiOperation("新增字典类型")
    @PostMapping("/types")
    public Result<Void> createType(@RequestBody SysDictType type) {
        dictTypeMapper.insert(type);
        return Result.ok();
    }

    @ApiOperation("编辑字典类型")
    @PutMapping("/types/{id}")
    public Result<Void> updateType(@PathVariable Long id, @RequestBody SysDictType type) {
        type.setId(id);
        dictTypeMapper.updateById(type);
        return Result.ok();
    }

    @ApiOperation("删除字典类型")
    @DeleteMapping("/types/{id}")
    public Result<Void> deleteType(@PathVariable Long id) {
        dictTypeMapper.deleteById(id);
        return Result.ok();
    }

    @ApiOperation("按类型查字典数据")
    @GetMapping("/data")
    public Result<List<SysDictData>> listData(@RequestParam String dictType) {
        return Result.ok(dictDataMapper.selectList(new LambdaQueryWrapper<SysDictData>()
                .eq(SysDictData::getDictType, dictType)
                .eq(SysDictData::getStatus, 1)
                .orderByAsc(SysDictData::getSort)));
    }

    @ApiOperation("新增字典数据")
    @PostMapping("/data")
    public Result<Void> createData(@RequestBody SysDictData data) {
        dictDataMapper.insert(data);
        return Result.ok();
    }

    @ApiOperation("编辑字典数据")
    @PutMapping("/data/{id}")
    public Result<Void> updateData(@PathVariable Long id, @RequestBody SysDictData data) {
        data.setId(id);
        dictDataMapper.updateById(data);
        return Result.ok();
    }

    @ApiOperation("删除字典数据")
    @DeleteMapping("/data/{id}")
    public Result<Void> deleteData(@PathVariable Long id) {
        dictDataMapper.deleteById(id);
        return Result.ok();
    }
}
