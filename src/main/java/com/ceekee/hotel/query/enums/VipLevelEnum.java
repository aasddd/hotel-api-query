package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * VIP等级枚举
 */
@Getter
public enum VipLevelEnum {
    /**
     * 无VIP
     */
    NONE(0, "无"),

    /**
     * CIP
     */
    CIP(1, "CIP"),

    /**
     * VIP
     */
    VIP(10, "VIP"),

    /**
     * VVIP
     */
    VVIP(20, "VVIP"),

    /**
     * SVIP
     */
    SVIP(30, "SVIP");

    private final int value;
    private final String description;

    VipLevelEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    /**
     * 根据值获取枚举
     */
    public static VipLevelEnum valueOf(int value) {
        for (VipLevelEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown VipLevelEnum value: " + value);
    }
}
