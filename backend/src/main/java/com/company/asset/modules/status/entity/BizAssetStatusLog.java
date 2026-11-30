package com.company.asset.modules.status.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.asset.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_asset_status_log")
public class BizAssetStatusLog extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long assetId;
    private String fromStatus;
    private String toStatus;
    private String bizType;
    private Long bizId;
    private String remark;
}
