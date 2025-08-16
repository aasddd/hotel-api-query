package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 是否有窗枚举
 */
@Getter
public enum HasWindowEnum {
    /**
     * 未明确
     */
    NOT_SURE(-1, "未明确"),
    /**
     * 无窗
     */
    NON(0, "无窗"),
    /**
     * 部分有窗
     */
    PART(1, "部分有窗"),
    /**
     * 有窗
     */
    YES(2, "有窗");

    private final int value;
    private final String description;

    HasWindowEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static HasWindowEnum valueOf(int value) {
        for (HasWindowEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown HasWindowEnum value: " + value);
    }
}