package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 酒店品牌类型
 */
@Getter
public enum BrandTypeEnum {

    /**
     * 经济连锁
     */
    ECONOMICAL(0, "经济连锁"),

    /**
     * 中端连锁
     */
    MIDDLE_END(1, "中端连锁"),

    /**
     * 高端连锁
     */
    HIGH_END(2, "高端连锁"),

    /**
     * 其他品牌
     */
    OTHERS(999, "其他品牌");

    private final int value;
    private final String description;

    BrandTypeEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    /**
     * 根据值获取枚举
     */
    public static BrandTypeEnum valueOf(int value) {
        for (BrandTypeEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown BrandTypeEnum value: " + value);
    }
}