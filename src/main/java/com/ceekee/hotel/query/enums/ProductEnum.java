package com.ceekee.hotel.query.enums;

import lombok.Getter;

@Getter
public enum ProductEnum {

    MAGAZINE(-10000, "凤凰杂志"),
    NONE(0, "空"),
    HOTEL(1, "酒店"),
    SCHEME(2, "包团定制"),
    SCENERY(3, "景点门票"),
    LINE(4, "旅行线路"),
    FLIGHT(5, "机票"),
    TRAIN(6, "火车"),
    CAR(7, "用车"),
    INSURANCE(8, "保险"),
    EXPRESS(9, "快递"),
    WAIMAI(10, "外卖"),
    COMMON(11, "公共"),
    MALL(20, "商城"),
    BUS(21, "汽车票"),
    INVOICE(30, "发票"),
    HOME_COMING(40, "返乡"),
    CARD(50, "折扣卡"),
    INTERNATIONAL_FLIGHT(51, "国际机票"),
    ANNUAL_FEE(70, "年费"),
    TEMPORARY_CAR(71, "临时用车"),
    DRIVE_CAR(72, "自驾"),
    GENERAL_PURPOSE_CAR(73, "通用用车"),
    OVER_TIME_CAR(74, "加班用车"),
    COMPANY_RECHARGE(98, "企业钱包充值"),
    RECHARGE(99, "充值"),
    ALIPAY_COMPANY_PAY(110, "企业码"),
    BUSINESS_ORDER(201, "出差单");

    private final int value;
    private final String description;

    ProductEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static ProductEnum valueOf(int value) {
        for (ProductEnum product : values()) {
            if (product.value == value) {
                return product;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return String.format("%s(%d): %s", name(), value, description);
    }
}