package com.ceekee.hotel.query.dto.room;


import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * 酒店房间动态配置响应
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelRoomDynamicConfigRes {

    /**
     * 供应商酒店ID
     */
    private String supplierHotelId;

    /**
     * 同步携程房态库存
     */
    private Boolean syncCtripRoom;

    /**
     * 同步美团房态库存
     */
    private Boolean syncMeituanRoom;

    /**
     * 同步飞猪房态库存
     */
    private Boolean syncFeizhuRoom;

    /**
     * 自动降价不超过初始底价百分比
     */
    private Integer basePriceRate;

    /**
     * 自动确认 每单房间数
     */
    private Integer confirmOrderRoomCount;

    /**
     * 自动确认 连住晚数
     */
    private Integer confirmOrderRoomStay;

    /**
     * 自动确认 最长等待时长 分钟
     */
    private Integer confirmOrderWaitTime;
}