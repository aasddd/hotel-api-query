package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 酒店业务管理操作枚举
 */
@Getter
public enum HotelBizManagementOperationEnum {
    /**
     * 不参与收益策略
     */
    CANNOT_BIZ(1, "不参与收益策略");

    private final int value;
    private final String description;

    HotelBizManagementOperationEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    /**
     * 根据值获取枚举
     */
    public static HotelBizManagementOperationEnum valueOf(int value) {
        for (HotelBizManagementOperationEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown HotelBizManagementOperationEnum value: " + value);
    }
}