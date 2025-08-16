package com.ceekee.hotel.query.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 亚朵用于订单操作的参数
 * 对应C#的YaDuoOrderParamsModel类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
public class YaDuoOrderParamsModel {

    /**
     * 卡号
     */
    @JsonProperty("CardNo")
    private String cardNo;

    /**
     * 会员id
     */
    @JsonProperty("MemberId")
    private Integer memberId;

    /**
     * 提前预订天数
     */
    @JsonProperty("AheadDays")
    private Integer aheadDays;

    /**
     * 至少入住天数（连住）
     */
    @JsonProperty("MinimumDays")
    private Integer minimumDays;

    /**
     * 结算价折扣
     */
    @JsonProperty("SettlementDiscount")
    private BigDecimal settlementDiscount = BigDecimal.ONE;

    /**
     * 活动结束日期
     */
    @JsonProperty("EndDate")
    private LocalDateTime endDate;

    /**
     * 是否签约
     */
    @JsonProperty("IsSign")
    private Boolean isSign;

    /**
     * 是否是分销memberid
     */
    @JsonProperty("IsDistribution")
    private Boolean isDistribution = true;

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

    /**
     * 是否只用于定价
     */
    @JsonProperty("IsPricing")
    private Boolean isPricing;

    /**
     * 亚朵查价类型
     * 没有托管信息的走分销41, 存在托管信息的，默认18，如果托管信息的扩展字段 [{"MemberId":87458229,"RoomRateTypeId":19},{"MemberId":88442386}] 指定了类型使用指定类型
     */
    @JsonProperty("RoomRateTypeId")
    private Integer roomRateTypeId = 18;
}