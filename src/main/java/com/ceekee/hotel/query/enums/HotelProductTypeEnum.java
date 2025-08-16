package com.ceekee.hotel.query.enums;


/**
 * 酒店产品类型枚举
 */
public enum HotelProductTypeEnum {
    PrePay(1, "预付酒店"),
    OnSite(2, "现付酒店");

    HotelProductTypeEnum(int code, String description) {
    }

}