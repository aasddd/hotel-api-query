package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 图片类型枚举
 */
@Getter
public enum ImageTypeEnum {

    /**
     * 外观
     */
    EXTERIOR(1, "外观"),

    /**
     * 公共区域
     */
    PUBLIC_AREA(2, "公共区域"),

    /**
     * 健身娱乐设施
     */
    FITNESS_ENTERTAINMENT(3, "健身娱乐设施"),

    /**
     * 餐饮/会议
     */
    DINING(4, "餐饮"),

    /**
     * 其他
     */
    OTHER(5, "其他"),

    /**
     * Logo
     */
    LOGO(6, "Logo");

    private final int code;
    private final String description;

    ImageTypeEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取对应的枚举值
     * @param code code值
     * @return 对应的枚举值，找不到返回null
     */
    public static ImageTypeEnum fromCode(int code) {
        for (ImageTypeEnum type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }
}