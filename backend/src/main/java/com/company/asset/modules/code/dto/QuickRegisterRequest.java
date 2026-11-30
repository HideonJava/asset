package com.company.asset.modules.code.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class QuickRegisterRequest {
    @NotBlank(message = "资产名称不能为空")
    private String assetName;
    private Long categoryId;
    private String barcode;
    private String rfidCode;
    private Long locationId;
    private Long deptId;
    private String brand;
    private String model;
}
