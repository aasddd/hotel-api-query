package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 资源类型枚举
 */
@Getter
public enum ResourceTypeNewEnum {

    /**
     * 不输出
     */
    NON(-1, "不输出"),

    /**
     * 托管价
     */
    TRUST(0, "托管价"),

    /**
     * 分销价
     */
    DISTRIBUTION(1, "分销价"),

    /**
     * 普通会员价
     */
    DEFAULT_MEMBER(2, "普通会员价"),

    /**
     * 个人会员价
     */
    PEOPLE_MEMBER(3, "个人会员价"),

    /**
     * 卡池会员价
     */
    CARD_POOL_MEMBER(4, "卡池会员价"),

    /**
     * ToC价
     */
    TO_C(6, "ToC价");

    private final int value;
    private final String description;

    ResourceTypeNewEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    /**
     * 根据值获取枚举
     */
    public static ResourceTypeNewEnum valueOf(int value) {
        for (ResourceTypeNewEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown ResourceTypeNewEnum value: " + value);
    }
}