package com.ceekee.hotel.query.enums;

import lombok.Getter;

@Getter
public enum QunarFlightPriceTypeEnum {

    ALL(0, "全产品"),
    STANDARD(2, "标准产品");

    private final int value;
    private final String description;

    QunarFlightPriceTypeEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static QunarFlightPriceTypeEnum valueOf(int value) {
        for (QunarFlightPriceTypeEnum priceType : values()) {
            if (priceType.value == value) {
                return priceType;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return String.format("%s(%d): %s", name(), value, description);
    }
}