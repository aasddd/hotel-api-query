package com.ceekee.hotel.query.enums;

import lombok.Getter;

@Getter
public enum SalesPriceChargeStandardEnum {

    NONE(0, "无"),
    COST(1, "毛利"),
    MARKET(2, "市场价"),
    REAL_COST(3, "成本价");

    private final int value;
    private final String description;

    SalesPriceChargeStandardEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static SalesPriceChargeStandardEnum valueOf(int value) {
        for (SalesPriceChargeStandardEnum standard : values()) {
            if (standard.value == value) {
                return standard;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return String.format("%s(%d): %s", name(), value, description);
    }
}