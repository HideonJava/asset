package com.company.asset.modules.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.asset.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_asset_category")
public class BizAssetCategory extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long parentId;
    private String categoryCode;
    private String categoryName;
    private String depreciationMethod;
    private Integer usefulLifeMonths;
    private BigDecimal residualRate;
    private Integer sort;
    private Integer status;
}
