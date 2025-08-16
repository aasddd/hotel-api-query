package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 酒店订单状态枚举
 */
@Getter
public enum HotelOrderStatusEnum {

    // ===== 初始和待处理状态 =====
    /**
     * 团房初始状态 - 确认中
     */
    P0(0, "确认中"),

    /**
     * 待支付(定金) - 待付款
     */
    P1(1, "待付款"),

    /**
     * 已支付定金 - 处理中
     */
    P3(2, "处理中"),

    /**
     * 待审批(一级审批) - 待审批
     */
    P4(3, "待审批"),

    /**
     * 待管理员审批(二级审批) - 待审批
     */
    P5(4, "待审批"),

    // ===== 取消状态 =====
    /**
     * 超时未支付 - 已取消
     */
    C1(10, "已取消"),

    /**
     * 申请取消 - 已取消
     */
    C2(11, "已取消"),

    /**
     * 确认无房 - 已取消
     */
    C3(12, "已取消"),

    /**
     * 审核驳回 - 已取消
     */
    C4(13, "已取消"),

    /**
     * 超时未审批 - 已取消
     */
    C5(14, "已取消"),

    /**
     * 顾客主动取消订单的最终状态 - 已取消
     */
    C6(15, "已取消"),

    // ===== 确认和入住准备状态 =====
    /**
     * 已支付定金 - 确认中
     */
    S1(20, "确认中"),

    /**
     * 待入住
     */
    S2(21, "待入住"),

    /**
     * 确认中
     */
    S3(22, "确认中"),

    /**
     * 待入住
     */
    S4(23, "待入住"),

    // ===== 尾款支付状态 =====
    /**
     * 待支付(尾款) - 待付款
     */
    T1(30, "待付款"),

    /**
     * 待入住
     */
    T2(31, "待入住"),

    /**
     * 待付房款 - 待付款
     */
    T3(32, "待付款"),

    // ===== 入住相关状态 =====
    /**
     * 已入住 - 入住中
     */
    H(40, "入住中"),

    /**
     * 已离店
     */
    L(41, "已离店"),

    /**
     * Noshow - 未入住
     */
    N(42, "未入住"),

    // ===== 退款状态 =====
    /**
     * 申请退款 - 退款中
     */
    P2(50, "退款中"),

    /**
     * 已退款
     */
    R(51, "已退款"),

    // ===== 特殊状态 =====
    /**
     * 报价中
     */
    Q(60, "报价中"),

    /**
     * 拦截中
     */
    I1(61, "拦截中"),

    /**
     * 拦截下单
     */
    I2(62, "拦截下单");

    private final int value;
    private final String description;

    HotelOrderStatusEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    /**
     * 根据状态值获取枚举
     */
    public static HotelOrderStatusEnum valueOf(int value) {
        for (HotelOrderStatusEnum status : values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown HotelOrderStatusEnum value: " + value);
    }

    /**
     * 判断是否为取消状态
     */
    public boolean isCancelled() {
        return this == C1 || this == C2 || this == C3 || this == C4 || this == C5 || this == C6;
    }

    /**
     * 判断是否为有效订单状态（非取消状态）
     */
    public boolean isValid() {
        return !isCancelled();
    }

    /**
     * 判断是否为待支付状态
     */
    public boolean isPendingPayment() {
        return this == P1 || this == T1 || this == T3;
    }

    /**
     * 判断是否为待审批状态
     */
    public boolean isPendingApproval() {
        return this == P4 || this == P5;
    }

    /**
     * 判断是否为确认中状态
     */
    public boolean isConfirming() {
        return this == P0 || this == S1 || this == S3;
    }

    /**
     * 判断是否为待入住状态
     */
    public boolean isPendingCheckIn() {
        return this == S2 || this == S4 || this == T2;
    }

    /**
     * 判断是否为入住相关状态（已入住、已离店、未入住）
     */
    public boolean isCheckInRelated() {
        return this == H || this == L || this == N;
    }

    /**
     * 判断是否为退款相关状态
     */
    public boolean isRefundRelated() {
        return this == P2 || this == R;
    }

    /**
     * 判断是否为特殊处理状态（报价中、拦截相关）
     */
    public boolean isSpecialProcessing() {
        return this == Q || this == I1 || this == I2;
    }

    @Override
    public String toString() {
        return String.format("%s(%d): %s", name(), value, description);
    }
}