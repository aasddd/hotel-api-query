package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 卖价类型枚举
 * 改写说明：将C#的内部枚举SalesPiceTypeEnum转换为独立的Java枚举
 */
@Getter
public enum SalesPriceTypeEnum {
    /**
     * 思客卖价
     */
    CEEKEE_SALES_PRICE(0, "思客卖价"),

    /**
     * 供应商卖价
     */
    SUPPLIER_SALES_PRICE(1, "供应商卖价"),

    /**
     * 复翼卖价
     */
    FU_YI_SALES_PRICE(11, "复翼卖价");

    private final int value;
    private final String description;

    SalesPriceTypeEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    /**
     * 根据值获取枚举
     */
    public static SalesPriceTypeEnum valueOf(int value) {
        for (SalesPriceTypeEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown SalesPriceTypeEnum value: " + value);
    }
}