package com.ceekee.hotel.query.dto.room;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

// 优惠券信息
@Data
@Builder
public class UsedCouponInfo {
    private String couponId;
    private String couponType;
    private BigDecimal discountAmount;
}