package com.company.asset.modules.code.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.asset.common.BusinessException;
import com.company.asset.common.PageResult;
import com.company.asset.common.ResultCode;
import com.company.asset.modules.asset.entity.BizAsset;
import com.company.asset.modules.asset.mapper.BizAssetMapper;
import com.company.asset.modules.asset.service.BizAssetService;
import com.company.asset.modules.code.dto.BatchCodeRequest;
import com.company.asset.modules.code.dto.BindCodeRequest;
import com.company.asset.modules.code.dto.QuickRegisterRequest;
import com.company.asset.modules.code.entity.BizAssetCodeBatch;
import com.company.asset.modules.code.mapper.BizAssetCodeBatchMapper;
import com.company.asset.modules.code.service.AssetCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AssetCodeServiceImpl implements AssetCodeService {

    private final BizAssetMapper assetMapper;
    private final BizAssetCodeBatchMapper batchMapper;
    private final BizAssetService assetService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bind(BindCodeRequest request) {
        BizAsset asset = assetMapper.selectById(request.getAssetId());
        if (asset == null) {
            throw new BusinessException(ResultCode.ASSET_NOT_FOUND);
        }
        if (StringUtils.hasText(request.getBarcode())) {
            Long cnt = assetMapper.selectCount(new LambdaQueryWrapper<BizAsset>()
                    .eq(BizAsset::getBarcode, request.getBarcode())
                    .ne(BizAsset::getId, request.getAssetId()));
            if (cnt != null && cnt > 0) {
                throw new BusinessException(ResultCode.CODE_ALREADY_BOUND);
            }
            asset.setBarcode(request.getBarcode());
        }
        if (StringUtils.hasText(request.getRfidCode())) {
            Long cnt = assetMapper.selectCount(new LambdaQueryWrapper<BizAsset>()
                    .eq(BizAsset::getRfidCode, request.getRfidCode())
                    .ne(BizAsset::getId, request.getAssetId()));
            if (cnt != null && cnt > 0) {
                throw new BusinessException(ResultCode.CODE_ALREADY_BOUND);
            }
            asset.setRfidCode(request.getRfidCode());
        }
        assetMapper.updateById(asset);
    }

    @Override
    public BizAssetCodeBatch createBatch(BatchCodeRequest request) {
        BizAssetCodeBatch batch = new BizAssetCodeBatch();
        batch.setBatchNo("BC" + IdUtil.getSnowflakeNextIdStr());
        batch.setPrefix(StringUtils.hasText(request.getPrefix()) ? request.getPrefix() : "AST");
        batch.setStartNo(request.getStartNo() == null ? 1 : request.getStartNo());
        batch.setQuantity(request.getQuantity());
        batch.setCodeType(StringUtils.hasText(request.getCodeType()) ? request.getCodeType() : "barcode");
        batch.setPrintTemplate(request.getPrintTemplate());
        batch.setStatus("created");
        batchMapper.insert(batch);
        return batch;
    }

    @Override
    public PageResult<BizAssetCodeBatch> pageBatch(long current, long size) {
        Page<BizAssetCodeBatch> page = batchMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<BizAssetCodeBatch>().orderByDesc(BizAssetCodeBatch::getId));
        return PageResult.of(page);
    }

    @Override
    public List<Map<String, Object>> printData(Long batchId) {
        BizAssetCodeBatch batch = batchMapper.selectById(batchId);
        if (batch == null) {
            throw new BusinessException("批量编码任务不存在");
        }
        List<Map<String, Object>> list = new ArrayList<>();
        int start = batch.getStartNo() == null ? 1 : batch.getStartNo();
        for (int i = 0; i < batch.getQuantity(); i++) {
            String code = batch.getPrefix() + String.format("%06d", start + i);
            Map<String, Object> item = new HashMap<>();
            item.put("code", code);
            item.put("codeType", batch.getCodeType());
            item.put("batchNo", batch.getBatchNo());
            item.put("printTemplate", batch.getPrintTemplate());
            list.add(item);
        }
        batch.setStatus("printed");
        batchMapper.updateById(batch);
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BizAsset quickRegister(QuickRegisterRequest request) {
        if (StringUtils.hasText(request.getBarcode())) {
            Long cnt = assetMapper.selectCount(new LambdaQueryWrapper<BizAsset>()
                    .eq(BizAsset::getBarcode, request.getBarcode()));
            if (cnt != null && cnt > 0) {
                throw new BusinessException(ResultCode.CODE_ALREADY_BOUND);
            }
        }
        BizAsset asset = new BizAsset();
        asset.setAssetCode("QR" + IdUtil.getSnowflakeNextIdStr());
        asset.setAssetName(request.getAssetName());
        asset.setCategoryId(request.getCategoryId());
        asset.setBarcode(request.getBarcode());
        asset.setRfidCode(request.getRfidCode());
        asset.setLocationId(request.getLocationId());
        asset.setDeptId(request.getDeptId());
        asset.setBrand(request.getBrand());
        asset.setModel(request.getModel());
        asset.setStatus("idle");
        asset.setPurchasePrice(BigDecimal.ZERO);
        asset.setNetValue(BigDecimal.ZERO);
        asset.setAccumulatedDepreciation(BigDecimal.ZERO);
        asset.setDepreciationMethod("straight_line");
        asset.setUsefulLifeMonths(60);
        asset.setResidualRate(new BigDecimal("0.05"));
        return assetService.createAsset(asset);
    }
}
