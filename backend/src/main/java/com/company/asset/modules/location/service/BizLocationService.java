package com.company.asset.modules.location.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.company.asset.modules.location.entity.BizLocation;

import java.util.List;
import java.util.Map;

public interface BizLocationService extends IService<BizLocation> {

    List<Map<String, Object>> tree();

    void createLocation(BizLocation location);

    void updateLocation(Long id, BizLocation location);

    void deleteLocation(Long id);
}
