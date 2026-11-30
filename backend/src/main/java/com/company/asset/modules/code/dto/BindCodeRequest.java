package com.company.asset.modules.code.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class BindCodeRequest {
    @NotNull(message = "资产ID不能为空")
    private Long assetId;
    private String barcode;
    private String rfidCode;
}
