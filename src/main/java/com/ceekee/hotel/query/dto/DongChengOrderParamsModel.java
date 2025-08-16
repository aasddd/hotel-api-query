package com.ceekee.hotel.query.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 东呈协议托管下单必传参数类
 * 对应C#的DongChengOrderParamsModel类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
public class DongChengOrderParamsModel {

    /**
     * 协议托管
     */
    @JsonProperty("IsSigned")
    private Boolean isSigned;

    /**
     * 价格码
     */
    @JsonProperty("RateCode")
    private String rateCode;

    /**
     * CardNo
     */
    @JsonProperty("CardNo")
    private String cardNo;

    /**
     * 价格日历
     */
    @JsonProperty("PriceDailys")
    private String priceDailys;

    /**
     * 折扣
     */
    @JsonProperty("PriceDiscount")
    private BigDecimal priceDiscount;

    /**
     * 是否东呈 呈企通平台
     */
    @JsonProperty("IsDossenPlat")
    private Boolean isDossenPlat = false;
}