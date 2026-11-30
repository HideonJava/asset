package com.company.asset.modules.location.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.asset.common.BusinessException;
import com.company.asset.modules.location.entity.BizLocation;
import com.company.asset.modules.location.mapper.BizLocationMapper;
import com.company.asset.modules.location.service.BizLocationService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BizLocationServiceImpl extends ServiceImpl<BizLocationMapper, BizLocation> implements BizLocationService {

    @Override
    public List<Map<String, Object>> tree() {
        List<BizLocation> list = list(new LambdaQueryWrapper<BizLocation>().orderByAsc(BizLocation::getSort));
        return build(list, 0L);
    }

    @Override
    public void createLocation(BizLocation location) {
        if (location.getParentId() == null) {
            location.setParentId(0L);
        }
        save(location);
    }

    @Override
    public void updateLocation(Long id, BizLocation location) {
        location.setId(id);
        updateById(location);
    }

    @Override
    public void deleteLocation(Long id) {
        long children = count(new LambdaQueryWrapper<BizLocation>().eq(BizLocation::getParentId, id));
        if (children > 0) {
            throw new BusinessException("存在子位置，无法删除");
        }
        removeById(id);
    }

    private List<Map<String, Object>> build(List<BizLocation> list, Long parentId) {
        return list.stream()
                .filter(l -> parentId.equals(l.getParentId() == null ? 0L : l.getParentId()))
                .map(l -> {
                    Map<String, Object> node = new HashMap<>();
                    node.put("id", l.getId());
                    node.put("parentId", l.getParentId());
                    node.put("locationCode", l.getLocationCode());
                    node.put("locationName", l.getLocationName());
                    node.put("locationType", l.getLocationType());
                    node.put("sort", l.getSort());
                    node.put("status", l.getStatus());
                    List<Map<String, Object>> children = build(list, l.getId());
                    if (!children.isEmpty()) {
                        node.put("children", children);
                    }
                    return node;
                }).collect(Collectors.toCollection(ArrayList::new));
    }
}
