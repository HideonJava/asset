package com.company.asset.modules.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("biz_asset_inventory_item")
public class BizAssetInventoryItem {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long inventoryId;
    private Long assetId;
    private String assetCode;
    private Long bookLocationId;
    private Long actualLocationId;
    private String result;
    private LocalDateTime scanTime;
    private String remark;
}
