package com.company.asset.modules.transfer.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.asset.common.BusinessException;
import com.company.asset.common.PageResult;
import com.company.asset.common.ResultCode;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.asset.mapper.BizAssetMapper;
import com.company.asset.modules.status.service.AssetStatusService;
import com.company.asset.modules.transfer.entity.BizAssetTransfer;
import com.company.asset.modules.transfer.entity.BizAssetTransferItem;
import com.company.asset.modules.transfer.mapper.BizAssetTransferItemMapper;
import com.company.asset.modules.transfer.mapper.BizAssetTransferMapper;
import com.company.asset.modules.transfer.service.BizTransferService;
import com.company.asset.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BizTransferServiceImpl implements BizTransferService {

    private final BizAssetTransferMapper transferMapper;
    private final BizAssetTransferItemMapper itemMapper;
    private final BizAssetMapper assetMapper;
    private final AssetStatusService assetStatusService;

    @Override
    public PageResult<BizAssetTransfer> page(long current, long size, String status) {
        Page<BizAssetTransfer> page = transferMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<BizAssetTransfer>()
                        .eq(StringUtils.hasText(status), BizAssetTransfer::getStatus, status)
                        .orderByDesc(BizAssetTransfer::getId));
        return PageResult.of(page);
    }

    @Override
    public BizAssetTransfer detail(Long id) {
        BizAssetTransfer transfer = transferMapper.selectById(id);
        if (transfer == null) {
            throw new BusinessException("调拨单不存在");
        }
        List<BizAssetTransferItem> items = itemMapper.selectList(new LambdaQueryWrapper<BizAssetTransferItem>()
                .eq(BizAssetTransferItem::getTransferId, id));
        transfer.setItems(items);
        return transfer;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BizAssetTransfer create(BizAssetTransfer transfer) {
        transfer.setTransferNo("TF" + IdUtil.getSnowflakeNextIdStr());
        transfer.setStatus("draft");
        transferMapper.insert(transfer);
        saveItems(transfer.getId(), transfer.getAssetIds());
        return detail(transfer.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, BizAssetTransfer transfer) {
        BizAssetTransfer exist = transferMapper.selectById(id);
        if (exist == null || !"draft".equals(exist.getStatus())) {
            throw new BusinessException(ResultCode.TRANSFER_STATUS_INVALID);
        }
        transfer.setId(id);
        transfer.setStatus(exist.getStatus());
        transfer.setTransferNo(exist.getTransferNo());
        transferMapper.updateById(transfer);
        itemMapper.delete(new LambdaQueryWrapper<BizAssetTransferItem>().eq(BizAssetTransferItem::getTransferId, id));
        saveItems(id, transfer.getAssetIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long id) {
        BizAssetTransfer transfer = requireStatus(id, "draft");
        transfer.setStatus("pending");
        transferMapper.updateById(transfer);
        for (BizAssetTransferItem item : items(id)) {
            assetStatusService.changeStatus(item.getAssetId(), "transferring", "transfer", id, "调拨提交");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, String remark) {
        BizAssetTransfer transfer = requireStatus(id, "pending");
        transfer.setStatus("approved");
        transfer.setApproveBy(currentUsername());
        transfer.setApproveTime(LocalDateTime.now());
        transfer.setApproveRemark(remark);
        transferMapper.updateById(transfer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, String remark) {
        BizAssetTransfer transfer = requireStatus(id, "pending");
        transfer.setStatus("rejected");
        transfer.setApproveBy(currentUsername());
        transfer.setApproveTime(LocalDateTime.now());
        transfer.setApproveRemark(remark);
        transferMapper.updateById(transfer);
        for (BizAssetTransferItem item : items(id)) {
            assetStatusService.changeStatus(item.getAssetId(), "in_use", "transfer", id, "调拨驳回恢复");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void execute(Long id) {
        BizAssetTransfer transfer = requireStatus(id, "approved");
        transfer.setStatus("executing");
        transferMapper.updateById(transfer);
        for (BizAssetTransferItem item : items(id)) {
            BizAsset asset = assetMapper.selectById(item.getAssetId());
            if (asset == null) {
                continue;
            }
            if (transfer.getToLocationId() != null) {
                asset.setLocationId(transfer.getToLocationId());
            }
            if (transfer.getToUserId() != null) {
                asset.setUserId(transfer.getToUserId());
            }
            if (transfer.getToDeptId() != null) {
                asset.setDeptId(transfer.getToDeptId());
            }
            assetMapper.updateById(asset);
            assetStatusService.changeStatus(item.getAssetId(), "in_use", "transfer", id, "调拨执行完成");
        }
        transfer.setStatus("done");
        transfer.setExecuteTime(LocalDateTime.now());
        transferMapper.updateById(transfer);
    }

    private void saveItems(Long transferId, List<Long> assetIds) {
        if (assetIds == null) {
            return;
        }
        for (Long assetId : assetIds) {
            BizAssetTransferItem item = new BizAssetTransferItem();
            item.setTransferId(transferId);
            item.setAssetId(assetId);
            itemMapper.insert(item);
        }
    }

    private List<BizAssetTransferItem> items(Long transferId) {
        return itemMapper.selectList(new LambdaQueryWrapper<BizAssetTransferItem>()
                .eq(BizAssetTransferItem::getTransferId, transferId));
    }

    private BizAssetTransfer requireStatus(Long id, String status) {
        BizAssetTransfer transfer = transferMapper.selectById(id);
        if (transfer == null || !status.equals(transfer.getStatus())) {
            throw new BusinessException(ResultCode.TRANSFER_STATUS_INVALID);
        }
        return transfer;
    }

    private String currentUsername() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof LoginUser) {
            return ((LoginUser) principal).getUsername();
        }
        return "system";
    }
}
