package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 华住会员价枚举
 */
@Getter
public enum MembershipPriceEnum {

    /**
     * 企业金会员 - 88含双早
     */
    C(1, "享88折金会员价"),

    /**
     * 企业银会员 - 92不含早
     */
    D(2, "享92折银会员价"),

    /**
     * 企业玫瑰金 - 88不含早
     */
    J(3, "享88折玫瑰金会员价"),

    /**
     * 企业铂金会员 - 85含双早
     */
    K(4, "享85折铂金会员价"),

    /**
     * 92含双早
     */
    U(5, "92含双早"),

    /**
     * 95含双早
     */
    O(6, "95含双早"),

    /**
     * 95不含早
     */
    T(7, "95不含早"),

    /**
     * 85双早
     */
    I(8, "85双早"),

    /**
     * 88单早
     */
    B(9, "88单早"),

    /**
     * 92无早
     */
    A(10, "92无早"),

    /**
     * 98无早
     */
    P(11, "98无早");

    private final int code;
    private final String description;

    MembershipPriceEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据代码获取枚举
     */
    public static MembershipPriceEnum fromCode(int code) {
        for (MembershipPriceEnum type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}