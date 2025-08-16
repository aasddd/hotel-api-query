package com.ceekee.hotel.query.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 华住下单必传参数类
 * 对应C#的HzOrderParamsModel类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
public class HzOrderParamsModel {

    /**
     * 担保模式
     */
    @JsonProperty("GuaranteeMode")
    private String guaranteeMode;

    /**
     * 入住类型
     */
    @JsonProperty("CheckInType")
    private String checkInType;

    /**
     * 活动ID
     */
    @JsonProperty("ActivityId")
    private String activityId;

    /**
     * 是否总对总
     */
    @JsonProperty("IsGroup")
    private Boolean isGroup;

    /**
     * 是否是会员价
     */
    @JsonProperty("IsSupplierMemberPrice")
    private Boolean isSupplierMemberPrice;

    /**
     * 价格日历
     */
    @JsonProperty("PriceDailys")
    private String priceDailys;

    /**
     * 华住会员手机号
     */
    @JsonProperty("SupplierMemberPhone")
    private String supplierMemberPhone;

    /**
     * 企业托管卡号
     */
    @JsonProperty("CardNo")
    private String cardNo;

    /**
     * 分销商TMC服务商名称
     */
    @JsonProperty("ExtendedInfo")
    private String extendedInfo;

    /**
     * 是否自己的托管卡(用于区分是否借卡)
     */
    @JsonProperty("IsSelf")
    private Boolean isSelf;

    /**
     * 折扣
     */
    @JsonProperty("PriceDiscount")
    private BigDecimal priceDiscount;
}