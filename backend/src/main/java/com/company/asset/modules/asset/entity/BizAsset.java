package com.company.asset.modules.asset.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.company.asset.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_asset")
public class BizAsset extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String assetCode;
    private String assetName;
    private Long categoryId;
    private String brand;
    private String model;
    private String imageUrl;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate purchaseDate;
    private BigDecimal purchasePrice;
    private String supplier;
    private String snCode;
    private String barcode;
    private String rfidCode;
    private Long locationId;
    private Long userId;
    private Long deptId;
    private String status;
    private String depreciationMethod;
    private Integer usefulLifeMonths;
    private BigDecimal residualRate;
    private BigDecimal accumulatedDepreciation;
    private BigDecimal netValue;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startUseDate;
    private String remark;
    @Version
    private Integer version;
}
