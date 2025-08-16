package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 分销定价价格类型
 */
@Getter
public enum DistributPricingPriceTypeEnum {

    /**
     * 分销价
     */
    DISTRIBUTION_PRICE(0, "分销价"),

    /**
     * 会员价
     */
    MEMBER_PRICE(1, "会员价"),

    /**
     * 自营价
     */
    CEEKEE_OPERATION_PRICE(2, "自营价"),

    /**
     * 托管价
     */
    TRUST_PRICE(3, "托管价"),

    /**
     * 零订高查会员价（美团）
     */
    ZERO_ORDER_MEMBER_PRICE(4, "零订高查会员价（美团）"),

    /**
     * 零订高查分销价
     */
    ZERO_ORDER_DISTRIBUTION_PRICE(5, "零订高查分销价"),

    /**
     * 卡池会员价
     */
    CARD_POLL_MEMBER_PRICE(6, "卡池会员价"),

    /**
     * 未产单酒店
     */
    NOT_ORDER_HOTEL(7, "未产单酒店");

    private final int value;
    private final String description;

    DistributPricingPriceTypeEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    /**
     * 根据值获取枚举
     */
    public static DistributPricingPriceTypeEnum valueOf(int value) {
        for (DistributPricingPriceTypeEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown DistributPricingPriceTypeEnum value: " + value);
    }
}
