package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 计费类型枚举
 */
@Getter
public enum ChargeTypeEnum {
    /**
     * 无
     */
    NONE(0, "无"),

    /**
     * 现金
     */
    CASH(1, "现金"),

    /**
     * 比例
     */
    RATIO(2, "比例");

    private final int code;
    private final String description;

    ChargeTypeEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取对应的枚举值
     *
     * @param code code值
     * @return 对应的枚举值，找不到返回null
     */
    public static ChargeTypeEnum fromCode(int code) {
        for (ChargeTypeEnum type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}