package com.ceekee.hotel.query.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 退款类型
 */
@Getter
@AllArgsConstructor
public enum RefundTypeEnum {

    /**
     * 优先退公司支付部分
     */
    TO_ENTERPRISE_FIRST(1, "优先退公司支付部分"),

    /**
     * 优先退个人支付部分
     */
    TO_PERSON_FIRST(2, "优先退个人支付部分"),

    /**
     * 按支付比例退款
     */
    BY_RATE(3, "按支付比例退款");

    private final int value;
    private final String description;

    /**
     * 根据值获取枚举
     * @param value 枚举值
     * @return RefundTypeEnum
     */
    public static RefundTypeEnum valueOf(int value) {
        for (RefundTypeEnum refundType : RefundTypeEnum.values()) {
            if (refundType.getValue() == value) {
                return refundType;
            }
        }
        throw new IllegalArgumentException("Invalid RefundTypeEnum value: " + value);
    }

    /**
     * 根据描述获取枚举
     * @param description 描述
     * @return RefundTypeEnum
     */
    public static RefundTypeEnum getByDescription(String description) {
        for (RefundTypeEnum refundType : RefundTypeEnum.values()) {
            if (refundType.getDescription().equals(description)) {
                return refundType;
            }
        }
        throw new IllegalArgumentException("Invalid RefundTypeEnum description: " + description);
    }
}