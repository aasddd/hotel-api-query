package com.ceekee.hotel.query.dto.room;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EbkOrderRetainedReq {
    /**
     * 退款金额
     */
    private BigDecimal amount;

    /**
     * 思客酒店id
     */
    private Long hotelId;

    /**
     * 操作类型 1正常退款 2提前离店 3取消订单
     */
    private Integer operateType;

    /**
     * 订单号
     */
    private Long orderSerialNo;

    /**
     * ebk酒店ID
     */
    private Long supplierHotelId;

    /**
     * 类型 1留存 2抵扣 3退回
     */
    private Integer type;
}
