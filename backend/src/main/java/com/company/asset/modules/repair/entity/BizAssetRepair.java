package com.company.asset.modules.repair.entity;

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
@TableName("biz_asset_repair")
public class BizAssetRepair extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String repairNo;
    private Long assetId;
    private String faultDesc;
    private String status;
    private Long reporterId;
    private Long assigneeId;
    private BigDecimal cost;
    private String resultDesc;
    private String approveBy;
    private LocalDateTime approveTime;
    private String approveRemark;
    private LocalDateTime executeTime;
}
