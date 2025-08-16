package com.ceekee.hotel.query.dto;

import lombok.Data;

/**
 * 酒店和房型根据关键字过滤
 */
@Data
public class FilterHotelOrRoomModel {

    /**
     * 企业Id
     */
    private long EnterpriseId;

    /**
     * 酒店名过滤关键字
     */
    private String HotelFilterKeyword;

    /**
     * 房型过滤关键字
     */
    private String RoomFilterKeyword;
}