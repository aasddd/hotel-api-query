package com.ceekee.hotel.query.dto.room;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 计算卖价时使用到的参数
 * 对应C#的CalculatePirceParametersModel类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CalculatePriceParametersModel {

    /**
     * 卖价
     */
    @JsonProperty("SalePrice")
    private BigDecimal salePrice;

    /**
     * 结算价
     */
    @JsonProperty("SettlePrice")
    private BigDecimal settlePrice;

    /**
     * 酒店供应商
     */
    @JsonProperty("SupplierType")
    private Integer supplierType;

    /**
     * 供应商单间夜优惠券金额
     */
    @JsonProperty("SupplierCouponUnitAmount")
    private BigDecimal supplierCouponUnitAmount;

    /**
     * 收益类型
     */
    @JsonProperty("IncomeType")
    private Integer incomeType;

    /**
     * 思客结算价
     */
    @JsonProperty("CeeKeeCostPrice")
    private BigDecimal ceeKeeCostPrice;
}