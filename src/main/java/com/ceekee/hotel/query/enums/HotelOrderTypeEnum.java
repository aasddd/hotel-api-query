package com.ceekee.hotel.query.enums;

/**
 * 酒店订单类型枚举
 * 对应C#的HotelOrderTypeEnum
 */
public enum HotelOrderTypeEnum {
    /** 自选订单(废弃) */
    ZI_XUAN_ORDER(1, "自选订单"),
    /** 智选订单(废弃) */
    ZHI_XUAN_ORDER(2, "智选订单"),
    /** 线上订单 */
    ON_LINE_ORDER(3, "线上单"),
    /** 线下单 */
    OFF_LINE_ORDER(4, "线下单"),
    /** 托管单 */
    TRUST_ORDER(5, "托管单"),
    /** 供应商会员单 */
    MEMBER_ORDER(6, "会员单"),
    /** 套卡（借用别人的托管卡号下的订单） */
    NOT_SELF_TRUST(7, "套卡"),
    /** 套会员（借用别人的会员下的订单） */
    NOT_SELF_SUPPLIER_MEMBER(8, "套会员");

    private final int value;
    private final String description;

    HotelOrderTypeEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() { return value; }
    public String getDescription() { return description; }

    public static HotelOrderTypeEnum valueOf(int value) {
        for (HotelOrderTypeEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown HotelOrderTypeEnum value: " + value);
    }
}