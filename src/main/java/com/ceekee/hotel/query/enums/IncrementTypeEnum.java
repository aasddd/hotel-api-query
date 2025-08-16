package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 增值产品类型枚举
 */
@Getter
public enum IncrementTypeEnum {

    NONE(0, "无"),

    /**
     * 火车票极速出票
     */
    TRAIN_TOPSPEED_TICKET(1, "极速出票"),

    /**
     * 立减优惠
     */
    PAY_COUPONS(2, "立减优惠"),

    /**
     * 支付手续费
     */
    PAYMENT_FEE(3, "支付手续费"),

    /**
     * 通用券
     */
    COMMON_COUPON(4, "通用券"),

    /**
     * 国内机票礼包
     */
    INTERNAL_FLIGHT_GIFT_PACKS(5, "国内机票礼包"),

    /**
     * 国内机票优惠券
     */
    INTERNAL_FLIGHT_COUPON(6, "国内机票优惠券"),

    /**
     * 航空意外险
     */
    FLIGHT_ACCIDENT(7, "航意险"),

    /**
     * 国内酒店优惠券
     */
    INTERNAL_HOTEL_COUPON(8, "国内酒店优惠券"),

    /**
     * 国内酒店礼包
     */
    INTERNAL_HOTEL_GIFT_PACKS(9, "国内酒店礼包"),

    /**
     * 行程单打印费
     */
    ITINERARY_PRINT(10, "行程单打印"),

    /**
     * 新人礼包
     */
    NEW_USER_GIFT_PACK(11, "新人礼包"),

    /**
     * 国际机票优惠券
     */
    INTERNATIONAL_FLIGHT_COUPON(12, "国际机票优惠券"),

    /**
     * 推荐红包
     */
    RECOMMEND_COUPON(13, "推荐红包"),

    /**
     * 华住优惠券
     */
    HZ_COUPON(14, "华住优惠券"),

    /**
     * 满减优惠券
     */
    MAN_JIAN_COUPON(15, "满减优惠券"),

    /**
     * 火车票免核验出票
     */
    TRAIN_NOT_NEED_CHECK(16, "免核验出票"),

    /**
     * 火车票免登录出票
     */
    TRAIN_NOT_LOGIN_CHECK(17, "免登录出票"),

    /**
     * 用车优惠券
     */
    CAR_COUPON(18, "用车优惠券"),

    /**
     * 国内酒店v2版本礼包
     * 包含送用车券
     */
    INTERNAL_HOTEL_V2_GIFT_PACKS(19, "国内酒店礼包"),

    /**
     * 国内机票v2版本礼包
     * 包含送用车券
     */
    INTERNAL_FLIGHT_V2_GIFT_PACKS(20, "国内机票v2版本礼包"),

    /**
     * 火车票v2版本礼包
     * 送用车券
     */
    TRAIN_V2_GIFT_PACKS(21, "火车票v2版本礼包"),

    /**
     * 企业优惠券满减配置
     */
    ENTERPRISE_MAN_JIAN_COUPON(22, "企业优惠券满减配置"),

    /**
     * 航延险
     */
    FLIGHT_DELAY(23, "航延险"),

    /**
     * 通用意外险
     */
    COMMON_INSURANCE_ACCIDENT(24, "通用意外险"),

    /**
     * 折扣券
     */
    DISCOUNT_COUPON(25, "折扣券"),

    /**
     * 线下火车票改签费
     */
    TRAIN_OFFLINE_ORDER_CHANGE(26, "线下火车票改签费"),

    /**
     * 线下火车票退票费
     */
    TRAIN_OFFLINE_ORDER_REFUND(27, "线下火车票退票费"),

    /**
     * 火车票代取费
     */
    TRAIN_TICKET_COLLECTION(28, "火车票代取费"),

    /**
     * 国内机票v3版本礼包
     */
    INTERNAL_FLIGHT_V3_GIFT_PACKS(29, "国内机票v3版本礼包"),

    /**
     * 企业立减券
     */
    PAY_COUPONS_FOR_COMPANY(32, "企业立减券"),

    /**
     * 立减优惠（个人）
     */
    PAY_COUPONS_FOR_PERSON(209, "立减优惠（个人）");

    private final int value;
    private final String description;

    IncrementTypeEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static IncrementTypeEnum valueOf(int value) {
        for (IncrementTypeEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown IncrementTypeEnum value: " + value);
    }
}