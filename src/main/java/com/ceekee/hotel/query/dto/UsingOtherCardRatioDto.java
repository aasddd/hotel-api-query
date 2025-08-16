package com.ceekee.hotel.query.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UsingOtherCardRatioDto {

    /**
     * 供应商
     */
    private Integer supplierType;

    /**
     * 走套卡的比例
     */
    private BigDecimal usingOtherCardRatio;
}
