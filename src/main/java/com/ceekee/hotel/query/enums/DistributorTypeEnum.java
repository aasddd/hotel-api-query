package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 分销商类型枚举
 */
@Getter
public enum DistributorTypeEnum {
    /**
     * 飞猪
     */
    FLIGGY(1, "飞猪"),

    /**
     * 美团
     */
    MEI_TUAN(2, "美团"),

    /**
     * 住哪
     */
    ZHU_NA(52385, "住哪"),

    /**
     * 神州浩天
     */
    SZHT(53189, "神州浩天");

    private final int code;
    private final String description;

    DistributorTypeEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取对应的枚举值
     *
     * @param code code值
     * @return 对应的枚举值，找不到返回null
     */
    public static DistributorTypeEnum fromCode(int code) {
        for (DistributorTypeEnum type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}