package com.ceekee.hotel.query.dto.policyquery;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 酒店需求降价模型
 * 改写说明：将C#的内部类HotelDemandDownPrice转换为独立的Java类
 */
@Data
@NoArgsConstructor
public class HotelDemandDownPriceModel {

    /**
     * 供应商房型ID
     */
    private String supplierRoomId;

    /**
     * 是否有会员价
     */
    private Boolean hasMemberPrice;

    /**
     * 早餐类型
     */
    private Integer breakfast;

    /**
     * 取消规则
     */
    private Integer cancelRule;
}