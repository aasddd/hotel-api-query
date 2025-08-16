package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 酒店变更规则枚举
 */
@Getter
public enum CancelRuleEnum {
    /**
     * 不可取消
     */
    NO_CANCEL(0, "不可取消"),
    /**
     * 免费取消
     */
    FREE_CANCEL(1, "免费取消"),
    /**
     * 限时取消
     */
    TIME_LIMITED_CANCEL(2, "限时取消"),
    /**
     * 付费取消
     */
    PAID_CANCEL(3, "付费取消");

    private final int value;
    private final String description;

    CancelRuleEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static CancelRuleEnum valueOf(int value) {
        for (CancelRuleEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown CancelRuleEnum value: " + value);
    }
}