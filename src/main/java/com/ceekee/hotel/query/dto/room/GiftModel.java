package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 礼包模型
 */
@Data
@NoArgsConstructor
public class GiftModel {
    private String giftId;
    private String giftName;
    private String desc;
    private String inventoryDesc; // 库存描述
    private String appointDesc; // 预约描述
    private String receptionTimes; // 时间限制
    private Integer price; // 市场价 单位分
    private Integer availableDateType; // 礼包生效规则:0 长期有效, 1 预订期间, 2 入住期间, 3 预订和入住期间
    private String adultMax;
    private String adultMin;
    private String childMax;
    private String childMin;
    private Integer giftTemplate; // 礼包类型。21 酒景 22 餐饮 23 酒套
    private String spoiName;
}