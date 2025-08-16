package com.ceekee.hotel.query.dto.room;


import com.ceekee.hotel.query.enums.InvoiceTitleEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 价格日历
 */
@Data
@NoArgsConstructor
public class PriceDaily {

    /**
     * 当日日期
     */
    private LocalDate daily;

    /**
     * 卖价
     */
    private int salesPrice;

    /**
     * 结算价
     */
    private BigDecimal settlePrice;

    /**
     * 代理商结算价
     */
    private BigDecimal agentSettlePrice = BigDecimal.ZERO;

    /**
     * 供应商接口输出价格，（暂用于亚朵计算取消结算金额）
     */
    private BigDecimal supplierPrice;

    /**
     * 剩余房量
     */
    private int quota;

    /**
     * 是否可订
     */
    private boolean isValid;

    /**
     * 思客精细化底价
     */
    private BigDecimal ceeKeeCostPrice;

    /**
     * 规则id
     */
    private String ceeKeeCostRuleId = "";

    /**
     * 思客精细化计算的卖价
     */
    private BigDecimal ceekeeSalesPrice;

    /**
     * 规则id
     */
    private Long ceeKeeSalesRuleId;

    /**
     * 用于思客精细化底价计算
     */
    private Integer ceekeeInvoiceType;

    /**
     * 价格类型
     */
    private int priceType;
}