package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 订单支付方式枚举
 */
@Getter
public enum DebitTypeEnum {

    /**
     * 无
     */
    NONE(0, "无"),

    /**
     * 授信
     */
    CREDIT(1, "授信"),

    /**
     * 一单一结
     */
    SINGLE_SETTLEMENT(2, "单结"),

    /**
     * 线下
     */
    OFFLINE(3, "线下"),

    /**
     * 企业钱包
     */
    ENTERPRISE_WALLET(4, "企业钱包"),

    /**
     * 支付宝代扣
     */
    ALIPAY_DEDUCT(5, "支付宝代扣"),

    /**
     * 支付宝(单位代付)
     */
    ALIPAY_COMPANY_PAY(6, "支付宝(单位代付)"),

    /**
     * 连连支付
     */
    LIANLIAN_PAY(7, "连连支付"),

    /**
     * 支付宝(拉卡拉授信)
     */
    ALIPAY_LAKALA_CREDIT(111, "支付宝(拉卡拉授信)");

    private final int value;
    /**
     * -- GETTER --
     *  获取枚举的描述，类似C#的GetDescription()
     */
    @Getter
    private final String description;

    DebitTypeEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    /**
     * 根据数值查找枚举
     */
    public static DebitTypeEnum fromValue(int value) {
        for (DebitTypeEnum debitType : values()) {
            if (debitType.value == value) {
                return debitType;
            }
        }
        return null;
    }

}