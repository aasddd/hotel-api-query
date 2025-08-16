package com.ceekee.hotel.query.enums;

/**
 * 服务费类型枚举
 */
public enum ServicePriceTypeEnum {

    /**
     * 线上预订服务费
     */
    BOOK(0, "线上预订服务费"),

    /**
     * 改签服务费
     */
    CHANGE(1, "改签服务费"),

    /**
     * 退票服务费（线上）
     */
    REFUND(2, "退票服务费"),

    /**
     * 托管服务费
     */
    TRUST(3, "托管服务费"),

    /**
     * 垫资费
     */
    ADVANCE_PAYMENT(4, "垫资费"),

    /**
     * 滞纳金
     */
    LATE_FEE(5, "滞纳金"),

    /**
     * 改签服务费(线下)
     */
    CHANGE_OFFLINE(6, "改签服务费"),

    /**
     * 退票服务费（线下）
     */
    REFUND_OFFLINE(7, "退票服务费"),

    /**
     * 线下预订服务费
     */
    BOOK_OFFLINE(10, "线下预订服务费"),

    /**
     * 退订费(线上)
     */
    CANCEL_FEE_ONLINE(11, "退订费(线上)"),

    /**
     * 退订费(线下)
     */
    CANCEL_FEE_OFFLINE(12, "退订费(线下)"),

    /**
     * 集团托管服务费
     */
    GROUP_TRUST(13, "集团托管服务费");

    private final int code;
    private final String description;

    ServicePriceTypeEnum(int code, String description) {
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
     * @return 对应的枚举，未找到返回null
     */
    public static ServicePriceTypeEnum fromCode(int code) {
        for (ServicePriceTypeEnum type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }

    /**
     * 判断是否为线上服务费类型
     *
     * @return 是否为线上类型
     */
    public boolean isOnline() {
        return this == BOOK || this == CHANGE || this == REFUND ||
                this == TRUST || this == ADVANCE_PAYMENT || this == LATE_FEE ||
                this == CANCEL_FEE_ONLINE || this == GROUP_TRUST;
    }

    /**
     * 判断是否为线下服务费类型
     *
     * @return 是否为线下类型
     */
    public boolean isOffline() {
        return this == CHANGE_OFFLINE || this == REFUND_OFFLINE ||
                this == BOOK_OFFLINE || this == CANCEL_FEE_OFFLINE;
    }

    /**
     * 判断是否为托管类型
     *
     * @return 是否为托管类型
     */
    public boolean isTrustType() {
        return this == TRUST || this == GROUP_TRUST;
    }
}