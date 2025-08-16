package com.ceekee.hotel.query.dto.room;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 政策mappings信息
 * 对应C#的PolicyMappingInfoModel类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
public class PolicyMappingInfoModel {

    /**
     * 政策id
     */
    @JsonProperty("PolicyId")
    private String policyId;

    /**
     * 供应商类型
     */
    @JsonProperty("SupplierType")
    private Integer supplierType;

    /**
     * 结算价
     */
    @JsonProperty("SettlePrice")
    private BigDecimal settlePrice;

    /**
     * 供应商政策id
     */
    @JsonProperty("SupplierPolicyId")
    private String supplierPolicyId;

    /**
     * 长政策id
     */
    @JsonProperty("LongPolicyId")
    private String longPolicyId;

    /**
     * 思客精细化底价
     */
    @JsonProperty("CeeKeeCostPrice")
    private BigDecimal ceeKeeCostPrice;

    /**
     * 是否是真实的托管政策
     * 何为真实托管政策：比如华住酒店，如果企业真实跟华住有合作关系，在思客做了托管，此为真是托管。
     * 如果企业没有跟华住合作，而是使用了差旅管家的账号（卡号）来获取华住价格政策，此政策标识为假的托管政策
     */
    @JsonProperty("IsRealHostedPrice")
    private Boolean isRealHostedPrice;

    /**
     * 是否走会员价接口
     */
    @JsonProperty("IsMemberPriceApi")
    private Boolean isMemberPriceApi;

    /**
     * 供应商会员Id
     */
    @JsonProperty("SupplierMemberId")
    private String supplierMemberId;

    /**
     * 预订限制标签
     */
    @JsonProperty("PolicyTags")
    private List<String> policyTags = new ArrayList<>();

    /**
     * 价格政策信息
     */
    @JsonProperty("OrderParams")
    private String orderParams = "";

    /**
     * (目前只有美团落地用)1、会员价，2、分销价，3、自营价、4、托管价
     * 注：
     * 1、当供应商类型是美团时，UnifiedPriceType=3,4  表示的是思客自营的资源托管在美团那边。这部分资源还是要当做思客自营或者思客托管的资源。
     */
    @JsonProperty("UnifiedPriceType")
    private Integer unifiedPriceType;

    /**
     * 房型政策信息
     */
    @JsonProperty("roomTypePolicyInfo")
    private Object roomTypePolicyInfo;

    /**
     * 失败原因
     */
    @JsonProperty("FailedReason")
    private String failedReason;

    /**
     * 命中优先级
     */
    @JsonProperty("MatchedIndex")
    private Integer matchedIndex;

    /**
     * 供应商商品标签
     */
    @JsonProperty("GoodsTag")
    private String goodsTag;

    /**
     * 供应商促销标签
     */
    @JsonProperty("Promotion")
    private String promotion;

    /**
     * 是否是即时确认
     */
    @JsonProperty("IsInstantConfirmation")
    private Boolean isInstantConfirmation;
}