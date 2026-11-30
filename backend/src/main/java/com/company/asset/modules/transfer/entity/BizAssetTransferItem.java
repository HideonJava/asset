package com.company.asset.modules.transfer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("biz_asset_transfer_item")
public class BizAssetTransferItem {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long transferId;
    private Long assetId;
    private String remark;
}
