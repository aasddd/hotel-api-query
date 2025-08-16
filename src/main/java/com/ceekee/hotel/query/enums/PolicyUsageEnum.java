package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 政策使用场景枚举
 */
@Getter
public enum PolicyUsageEnum {
    NORMAL(0, "正常输出政策"),
    refertostock(1, "参考库存"),
    HazhuPriceReferToCtrip(2, "该政策是否套华住卡"),
    PolicyFilter(3, "政策屏蔽");

    private final int value;
    private final String description;

    PolicyUsageEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static PolicyUsageEnum valueOf(int value) {
        for (PolicyUsageEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown PolicyUsageEnum value: " + value);
    }
}