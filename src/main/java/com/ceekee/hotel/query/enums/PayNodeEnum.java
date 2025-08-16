package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 支付时间节点枚举
 */
@Getter
public enum PayNodeEnum {
    /**
     * 预付（预订时立即支付）
     */
    PRE_PAY(1, "在线付"),
    /**
     * 普通现付（到店付款）
     */
    ON_SITE(2, "到店付"),
    /**
     * 担保现付（预订时提供单保信息，到店付款）
     */
    GUARANTEE(3, "担保");

    private final int value;
    private final String description;

    PayNodeEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static PayNodeEnum valueOf(int value) {
        for (PayNodeEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown PayNodeEnum value: " + value);
    }
}