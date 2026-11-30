package com.company.asset.modules.repair.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.asset.common.BusinessException;
import com.company.asset.common.PageResult;
import com.company.asset.common.ResultCode;
import com.company.asset.modules.repair.entity.BizAssetRepair;
import com.company.asset.modules.repair.mapper.BizAssetRepairMapper;
import com.company.asset.modules.repair.service.RepairService;
import com.company.asset.modules.status.service.AssetStatusService;
import com.company.asset.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RepairServiceImpl implements RepairService {

    private final BizAssetRepairMapper repairMapper;
    private final AssetStatusService assetStatusService;

    @Override
    public PageResult<BizAssetRepair> page(long current, long size, String status) {
        return PageResult.of(repairMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<BizAssetRepair>()
                        .eq(StringUtils.hasText(status), BizAssetRepair::getStatus, status)
                        .orderByDesc(BizAssetRepair::getId)));
    }

    @Override
    public BizAssetRepair detail(Long id) {
        return repairMapper.selectById(id);
    }

    @Override
    public BizAssetRepair create(BizAssetRepair repair) {
        repair.setRepairNo("RP" + IdUtil.getSnowflakeNextIdStr());
        repair.setStatus("draft");
        repairMapper.insert(repair);
        return repair;
    }

    @Override
    public void update(Long id, BizAssetRepair repair) {
        BizAssetRepair exist = require(id, "draft");
        repair.setId(id);
        repair.setRepairNo(exist.getRepairNo());
        repair.setStatus(exist.getStatus());
        repairMapper.updateById(repair);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long id) {
        BizAssetRepair repair = require(id, "draft");
        repair.setStatus("pending");
        repairMapper.updateById(repair);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, String remark) {
        BizAssetRepair repair = require(id, "pending");
        repair.setStatus("approved");
        repair.setApproveBy(username());
        repair.setApproveTime(LocalDateTime.now());
        repair.setApproveRemark(remark);
        repairMapper.updateById(repair);
        assetStatusService.changeStatus(repair.getAssetId(), "repairing", "repair", id, "报修审批通过");
    }

    @Override
    public void reject(Long id, String remark) {
        BizAssetRepair repair = require(id, "pending");
        repair.setStatus("rejected");
        repair.setApproveBy(username());
        repair.setApproveTime(LocalDateTime.now());
        repair.setApproveRemark(remark);
        repairMapper.updateById(repair);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void execute(Long id, String resultDesc, BigDecimal cost) {
        BizAssetRepair repair = repairMapper.selectById(id);
        if (repair == null || (!"approved".equals(repair.getStatus()) && !"processing".equals(repair.getStatus()))) {
            throw new BusinessException(ResultCode.REPAIR_STATUS_INVALID);
        }
        repair.setStatus("processing");
        repair.setResultDesc(resultDesc);
        if (cost != null) {
            repair.setCost(cost);
        }
        repair.setExecuteTime(LocalDateTime.now());
        repair.setStatus("done");
        repairMapper.updateById(repair);
        assetStatusService.changeStatus(repair.getAssetId(), "in_use", "repair", id, "维修完工");
    }

    @Override
    public void close(Long id) {
        BizAssetRepair repair = require(id, "done");
        repair.setStatus("closed");
        repairMapper.updateById(repair);
    }

    private BizAssetRepair require(Long id, String status) {
        BizAssetRepair repair = repairMapper.selectById(id);
        if (repair == null || !status.equals(repair.getStatus())) {
            throw new BusinessException(ResultCode.REPAIR_STATUS_INVALID);
        }
        return repair;
    }

    private String username() {
        Object p = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return p instanceof LoginUser ? ((LoginUser) p).getUsername() : "system";
    }
}
