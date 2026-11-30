package com.company.asset.modules.inventory.dto;

import lombok.Data;

@Data
public class ScanRequest {
    private String assetCode;
    private String barcode;
    private Long actualLocationId;
}
