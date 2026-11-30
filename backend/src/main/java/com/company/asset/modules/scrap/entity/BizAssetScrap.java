package com.company.asset.modules.scrap.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.asset.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_asset_scrap")
public class BizAssetScrap extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String scrapNo;
    private Long assetId;
    private String reason;
    private BigDecimal residualValue;
    private String status;
    private String approveBy;
    private LocalDateTime approveTime;
    private String approveRemark;
    private LocalDateTime executeTime;
}
