package com.ceekee.hotel.query.enums;


/**
 * 服务费计费标准枚举
 */
public enum ServicePriceStandardEnum {

    /**
     * 无
     */
    NONE(0, "无"),

    /**
     * 按单计费
     */
    ORDER(1, "按单计费"),

    /**
     * 机票：航段、酒店：间夜、火车票：张
     */
    UNIT(2, "机票：航段、酒店：间夜、火车票：张"),

    /**
     * 房费
     */
    ROOM_FEE(3, "房费");

    private final int code;
    private final String description;

    ServicePriceStandardEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据代码获取枚举
     *
     * @param code 代码值
     * @return 对应的枚举，未找到返回NONE
     */
    public static ServicePriceStandardEnum fromCode(int code) {
        for (ServicePriceStandardEnum standard : values()) {
            if (standard.getCode() == code) {
                return standard;
            }
        }
        return NONE;
    }

    /**
     * 判断是否为按数量计费（单位计费）
     *
     * @return 是否按数量计费
     */
    public boolean isUnitBased() {
        return this == UNIT;
    }

    /**
     * 判断是否为按订单计费
     *
     * @return 是否按订单计费
     */
    public boolean isOrderBased() {
        return this == ORDER;
    }

    /**
     * 判断是否为按房费计费
     *
     * @return 是否按房费计费
     */
    public boolean isRoomFeeBased() {
        return this == ROOM_FEE;
    }

    /**
     * 判断是否需要计算费用（非NONE）
     *
     * @return 是否需要计算费用
     */
    public boolean needCalculation() {
        return this != NONE;
    }
}