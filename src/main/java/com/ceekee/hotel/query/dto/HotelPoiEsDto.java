package com.ceekee.hotel.query.dto;


import lombok.Data;

/**
 * 酒店POI ES数据传输对象
 */
@Data
public class HotelPoiEsDto {

    private long hotelId;

    private int cityCode;

    private String name;

    private int type;

    private String distance;

    private String coordinates;

    private String directions;

    private int poiType;
}