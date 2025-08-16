package com.ceekee.hotel.query.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 锦江协议托管下单必传参数类
 * 对应C#的JinJiangOrderParamsModel类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
public class JinJiangOrderParamsModel {

    /**
     * AppId
     */
    @JsonProperty("AppId")
    private String appId;

    /**
     * AppKey
     */
    @JsonProperty("AppKey")
    private String appKey;

    /**
     * 折扣
     */
    @JsonProperty("PriceDiscount")
    private BigDecimal priceDiscount;

    /**
     * 账号ID 针对多账号时使用
     */
    @JsonProperty("AccountId")
    private Integer accountId;
}