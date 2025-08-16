package com.ceekee.hotel.query.dto.room;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 政策费用信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyFee {

    /**
     * 不含税的房费
     */
    private BigDecimal roomExclusive;

    /**
     * 税和其它费用
     */
    private BigDecimal taxAndFee;

    /**
     * 税费
     */
    private BigDecimal saleTax;

    /**
     * 酒店费用
     */
    private BigDecimal propertyFee;

    /**
     * 附加费用
     */
    private BigDecimal surcharge;

    /**
     * 含税费用(卖价)
     */
    private BigDecimal inclusive;

    /**
     * 含税结算费用(卖价)
     */
    private BigDecimal inclusiveSettle;

    /**
     * tripwise服务费
     */
    private BigDecimal serviceFee;

    /**
     * 供应商原始价格
     */
    private BigDecimal supplierOriginInclusive;

    // ========== 到店支付部分 ==========

    /**
     * 到店费用
     */
    private BigDecimal propertyCollectFee;

    /**
     * 额外费用
     */
    private BigDecimal mandatoryFee;

    /**
     * 度假费用
     */
    private BigDecimal resortFee;

    /**
     * 度假费用
     */
    private BigDecimal mandatoryTax;
}