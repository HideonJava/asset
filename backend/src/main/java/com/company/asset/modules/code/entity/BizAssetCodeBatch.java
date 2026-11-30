package com.company.asset.modules.code.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.company.asset.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_asset_code_batch")
public class BizAssetCodeBatch extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String batchNo;
    private String prefix;
    private Integer startNo;
    private Integer quantity;
    private String codeType;
    private String status;
    private String printTemplate;
}
