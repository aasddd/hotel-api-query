package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 赠送优惠券
 */
@Data
@NoArgsConstructor
public class GiveCoupon {
    /**
     * 数量
     */
    private int count;

    /**
     * 券ID
     */
    private Long couponId;

    /**
     * 优惠券名称
     */
    private String couponDesc;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 优惠券金额
     */
    private BigDecimal couponAmount;
}
