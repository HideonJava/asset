package com.company.asset.modules.code.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class BatchCodeRequest {
    private String prefix;
    private Integer startNo;
    @NotNull
    @Min(1)
    private Integer quantity;
    private String codeType;
    private String printTemplate;
}
