package com.ceekee.hotel.query.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 如家下单必传参数类
 * 对应C#的RuJiaOrderParamsModel类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
public class RuJiaOrderParamsModel {

    /**
     * 托管卡号
     */
    @JsonProperty("ContractNo")
    private String contractNo;

    /**
     * 折扣
     */
    @JsonProperty("PriceDiscount")
    private BigDecimal priceDiscount;

    /**
     * 促销活动编号
     */
    @JsonProperty("ActCd")
    private String actCd;
}