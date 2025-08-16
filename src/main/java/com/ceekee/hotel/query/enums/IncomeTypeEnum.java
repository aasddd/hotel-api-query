package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 收益类型枚举
 */
@Getter
public enum IncomeTypeEnum {
    /**
     * 默认
     */
    NON(0, "默认"),
    /**
     * 造取消政策
     */
    MAKE_FEEL_REFUND(1, "造取消政策"),
    /**
     * 造早餐
     */
    MAKE_BREAKFAST(2, "造早餐"),
    /**
     * 造房型
     */
    MAKE_ROOM_TYPE(3, "造房型"),
    /**
     * 推荐房型
     */
    RECOMMEND_ROOM_TYPE(4, "推荐房型"),
    /**
     * 加价策略
     */
    ADD_PRICE(5, "加价策略"),
    /**
     * 升级房型
     */
    UP_ROOM(6, "升级房型"),
    /**
     * 造取消险房型
     */
    MAKE_CANCEL_INSURE(7, "造取消险房型"),
    /**
     * 最小价策略
     */
    MIN_POLICY(8, "最小价政策定价"),
    /**
     * 统计选订最小价的情况
     */
    ALL_MIN_POLICY(9, "统计选订最小价的情况"),
    /**
     * 造提前政策
     */
    ADVANCE_POLICY(10, "造提前政策"),
    /**
     * 造协议政策
     */
    PROTOCOL_POLICY(11, "造协议政策"),
    /**
     * 造专票政策
     */
    INVOICE_POLICY(12, "造专票政策"),
    /**
     * 策略推荐
     */
    RECOMMEND_RULE_ROOM_TYPE(13, "策略推荐"),
    /**
     * 独家政策
     */
    ONLY_POLICY(14, "独家政策"),
    /**
     * 退订无忧替换政策
     */
    FREE_CANCEL_REPLACE(15, "退订无忧替换政策"),
    /**
     * 分销自动化定价降价
     */
    DISTRIBUTE_AUTO_PRICE_DOWN(16, "分销自动化定价降价"),
    /**
     * 分销自动化定价加价
     */
    DISTRIBUTE_AUTO_PRICE_UP(17, "分销自动化定价加价"),
    /**
     * 造礼包房型
     */
    MAKE_GIFT_ROOM_TYPE(18, "造礼包房型");

    private final int value;
    private final String description;

    IncomeTypeEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static IncomeTypeEnum valueOf(int value) {
        for (IncomeTypeEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown IncomeTypeEnum value: " + value);
    }
}
