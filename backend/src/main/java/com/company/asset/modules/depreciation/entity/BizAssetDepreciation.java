package com.company.asset.modules.depreciation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.asset.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_asset_depreciation")
public class BizAssetDepreciation extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long assetId;
    private String period;
    private String method;
    private BigDecimal originalValue;
    private BigDecimal depreciationAmount;
    private BigDecimal accumulated;
    private BigDecimal netValue;
    private String status;
}
