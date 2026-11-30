package com.company.asset.modules.inventory.entity;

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
@TableName("biz_asset_inventory")
public class BizAssetInventory extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String inventoryNo;
    private String title;
    private String scopeType;
    private Long scopeId;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String remark;

    @TableField(exist = false)
    private List<BizAssetInventoryItem> items;
}
