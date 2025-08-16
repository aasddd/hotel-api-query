package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 常旅证件类型枚举
 */
@Getter
public enum IdentityTypeEnum {
    /**
     * 无
     */
    NONE(0, "无"),
    /**
     * 身份证
     */
    IDENTITY_CARD(1, "身份证"),
    /**
     * 护照
     */
    PASSPORT(2, "护照"),
    /**
     * 军官证
     */
    OFFICIAL_CARD(3, "军官证"),
    /**
     * 士兵证
     */
    SOLDBUCH(4, "士兵证"),
    /**
     * 台湾居民来往大陆通行证(台胞证)
     */
    TAIWAN_COMPATRIOT_CARD(5, "台湾居民来往大陆通行证(台胞证)"),
    /**
     * 其他
     */
    OTHER(6, "其他"),
    /**
     * 港澳居民来往内地通行证(回乡证)
     */
    HOME_VISITING_CERTIFICATE(7, "港澳居民来往内地通行证(回乡证)"),
    /**
     * 国际海员证
     */
    INTERNATIONAL_SEAMAN_CARD(8, "国际海员证"),
    /**
     * 港澳通行证
     */
    HONG_KONG_MACAO_PASS(9, "港澳通行证"),
    /**
     * 台湾通行证
     */
    TAIWAN_PASS(10, "台湾通行证"),
    /**
     * 港澳台居民居住证
     */
    GAT_RESIDENTIAL_PASS(11, "港澳台居民居住证"),
    /**
     * 外国人永久居留身份证
     */
    FOREIGN_IDENTITY_CARD(12, "外国人永久居留身份证"),
    /**
     * 港澳居民居住证
     */
    GA_RESIDENTIAL_PASS(20, "港澳居民居住证"),
    /**
     * 台湾居民居住证
     */
    T_RESIDENTIAL_PASS(30, "台湾居民居住证");

    private final int value;
    private final String description;

    IdentityTypeEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static IdentityTypeEnum valueOf(int value) {
        for (IdentityTypeEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown IdentityTypeEnum value: " + value);
    }
}
