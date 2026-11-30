package com.company.asset.modules.transfer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.asset.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_asset_transfer")
public class BizAssetTransfer extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String transferNo;
    private Long fromLocationId;
    private Long toLocationId;
    private Long fromUserId;
    private Long toUserId;
    private Long fromDeptId;
    private Long toDeptId;
    private String reason;
    private String status;
    private String approveBy;
    private LocalDateTime approveTime;
    private String approveRemark;
    private LocalDateTime executeTime;

    @TableField(exist = false)
    private List<Long> assetIds;

    @TableField(exist = false)
    private List<BizAssetTransferItem> items;
}
