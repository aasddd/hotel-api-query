package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 发票抬头类型枚举
 */
@Getter
public enum InvoiceTitleEnum {
    /**
     * 个人
     */
    PERSON(0, "个人"),
    /**
     * 大发票普票
     */
    COMPANY(1, "大发票普票"),
    /**
     * 大发票专票
     */
    COMPANY_INDI(2, "大发票专票"),
    /**
     * 专普并用
     */
    COMPANY_OR_INDI(3, "专普并用"),
    /**
     * 行程单+差额普票
     */
    ITINERARY_AND_COMPANY(4, "行程单+差额普票"),
    /**
     * 行程单+差额专票
     */
    ITINERARY_AND_COMPANY_INDI(5, "行程单+差额专票"),
    /**
     * 票根
     */
    TICKET_STUB(6, "票根"),
    /**
     * 国外开的发票称为Invoice，跟国内有差别
     */
    INVOICE(7, "Invoice"),
    /**
     * 普升专
     */
    TICKET_COMMON_TO_INDI(8, "普升专"),
    /**
     * 供应商原始发票
     */
    SUPPLIER_INVOICE(9, "供应商原始发票"),
    /**
     * 不开票
     */
    NONE(99, "不开票");

    private final int value;
    private final String description;

    InvoiceTitleEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static InvoiceTitleEnum valueOf(int value) {
        for (InvoiceTitleEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown InvoiceTitleEnum value: " + value);
    }
}
