package com.company.asset.modules.status.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.asset.common.BusinessException;
import com.company.asset.common.ResultCode;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.asset.mapper.BizAssetMapper;
import com.company.asset.modules.status.entity.BizAssetStatusLog;
import com.company.asset.modules.status.mapper.BizAssetStatusLogMapper;
import com.company.asset.modules.status.service.AssetStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssetStatusServiceImpl implements AssetStatusService {

    private final BizAssetMapper assetMapper;
    private final BizAssetStatusLogMapper statusLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long assetId, String toStatus, String bizType, Long bizId, String remark) {
        BizAsset asset = assetMapper.selectById(assetId);
        if (asset == null) {
            throw new BusinessException(ResultCode.ASSET_NOT_FOUND);
        }
        String from = asset.getStatus();
        asset.setStatus(toStatus);
        assetMapper.updateById(asset);
        BizAssetStatusLog log = new BizAssetStatusLog();
        log.setAssetId(assetId);
        log.setFromStatus(from);
        log.setToStatus(toStatus);
        log.setBizType(bizType);
        log.setBizId(bizId);
        log.setRemark(remark);
        statusLogMapper.insert(log);
    }

    @Override
    public List<BizAssetStatusLog> logs(Long assetId) {
        return statusLogMapper.selectList(new LambdaQueryWrapper<BizAssetStatusLog>()
                .eq(BizAssetStatusLog::getAssetId, assetId)
                .orderByDesc(BizAssetStatusLog::getId));
    }
}
