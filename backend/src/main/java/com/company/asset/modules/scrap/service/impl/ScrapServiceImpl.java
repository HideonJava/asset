package com.company.asset.modules.scrap.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.asset.common.BusinessException;
import com.company.asset.common.PageResult;
import com.company.asset.common.ResultCode;
import com.company.asset.modules.scrap.entity.BizAssetScrap;
import com.company.asset.modules.scrap.mapper.BizAssetScrapMapper;
import com.company.asset.modules.scrap.service.ScrapService;
import com.company.asset.modules.status.service.AssetStatusService;
import com.company.asset.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ScrapServiceImpl implements ScrapService {

    private final BizAssetScrapMapper scrapMapper;
    private final AssetStatusService assetStatusService;

    @Override
    public PageResult<BizAssetScrap> page(long current, long size, String status) {
        return PageResult.of(scrapMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<BizAssetScrap>()
                        .eq(StringUtils.hasText(status), BizAssetScrap::getStatus, status)
                        .orderByDesc(BizAssetScrap::getId)));
    }

    @Override
    public BizAssetScrap detail(Long id) {
        return scrapMapper.selectById(id);
    }

    @Override
    public BizAssetScrap create(BizAssetScrap scrap) {
        scrap.setScrapNo("SC" + IdUtil.getSnowflakeNextIdStr());
        scrap.setStatus("draft");
        scrapMapper.insert(scrap);
        return scrap;
    }

    @Override
    public void update(Long id, BizAssetScrap scrap) {
        BizAssetScrap exist = require(id, "draft");
        scrap.setId(id);
        scrap.setScrapNo(exist.getScrapNo());
        scrap.setStatus(exist.getStatus());
        scrapMapper.updateById(scrap);
    }

    @Override
    public void submit(Long id) {
        BizAssetScrap scrap = require(id, "draft");
        scrap.setStatus("pending");
        scrapMapper.updateById(scrap);
    }

    @Override
    public void approve(Long id, String remark) {
        BizAssetScrap scrap = require(id, "pending");
        scrap.setStatus("approved");
        scrap.setApproveBy(username());
        scrap.setApproveTime(LocalDateTime.now());
        scrap.setApproveRemark(remark);
        scrapMapper.updateById(scrap);
    }

    @Override
    public void reject(Long id, String remark) {
        BizAssetScrap scrap = require(id, "pending");
        scrap.setStatus("rejected");
        scrap.setApproveBy(username());
        scrap.setApproveTime(LocalDateTime.now());
        scrap.setApproveRemark(remark);
        scrapMapper.updateById(scrap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void execute(Long id) {
        BizAssetScrap scrap = require(id, "approved");
        scrap.setStatus("done");
        scrap.setExecuteTime(LocalDateTime.now());
        scrapMapper.updateById(scrap);
        assetStatusService.changeStatus(scrap.getAssetId(), "scrapped", "scrap", id, "报废执行");
    }

    @Override
    public void close(Long id) {
        BizAssetScrap scrap = require(id, "done");
        scrap.setStatus("closed");
        scrapMapper.updateById(scrap);
    }

    private BizAssetScrap require(Long id, String status) {
        BizAssetScrap scrap = scrapMapper.selectById(id);
        if (scrap == null || !status.equals(scrap.getStatus())) {
            throw new BusinessException(ResultCode.SCRAP_STATUS_INVALID);
        }
        return scrap;
    }

    private String username() {
        Object p = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return p instanceof LoginUser ? ((LoginUser) p).getUsername() : "system";
    }
}
