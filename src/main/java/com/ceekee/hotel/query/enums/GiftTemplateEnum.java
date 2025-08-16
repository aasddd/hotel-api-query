package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 礼包模板枚举
 * 对应C#的GiftTemplateEnum
 */
@Getter
public enum GiftTemplateEnum {

    /**
     * 酒景
     */
    WINE_SCENERY(21, "酒景"),

    /**
     * 餐饮
     */
    CATERING(22, "餐饮"),

    /**
     * 酒套
     */
    WINE_PACKAGE(23, "酒套");

    private final Integer value;
    private final String description;

    GiftTemplateEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    /**
     * 根据值获取枚举
     *
     * @param value 枚举值
     * @return 对应的枚举，如果不存在则抛出异常
     */
    public static GiftTemplateEnum valueOf(Integer value) {
        if (value == null) {
            throw new IllegalArgumentException("GiftTemplateEnum value cannot be null");
        }

        for (GiftTemplateEnum type : values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown GiftTemplateEnum value: " + value);
    }

    /**
     * 根据值获取枚举，如果不存在返回null
     *
     * @param value 枚举值
     * @return 对应的枚举，如果不存在则返回null
     */
    public static GiftTemplateEnum valueOfOrNull(Integer value) {
        if (value == null) {
            return null;
        }

        for (GiftTemplateEnum type : values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        return null;
    }
}