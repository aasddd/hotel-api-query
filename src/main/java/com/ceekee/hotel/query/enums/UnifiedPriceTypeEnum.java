package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 统一价格类型枚举
 */
@Getter
public enum UnifiedPriceTypeEnum {
    UNKNOWN(0, "未知"),
    MEMBER_PRICE(1, "会员价"),
    DISTRIBUTION_PRICE(2, "分销价"),
    CEEKEE_OPERATION_PRICE(3, "自营价"),
    TRUST_PRICE(4, "托管价"),
    PACKAGED_OF_PLANE(5, "机酒打包"),
    MeituanToCPrice(5, "美团toC分销价"),
    Huazhu85DiscountWithBreakfastPrice(5, "华住85折含早价"),
    ;

    private final int value;
    private final String description;

    UnifiedPriceTypeEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static UnifiedPriceTypeEnum valueOf(int value) {
        for (UnifiedPriceTypeEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown UnifiedPriceTypeEnum value: " + value);
    }
}