package com.ceekee.hotel.query.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 酒店设施ES数据传输对象
 */
@Data
@Builder
public class HotelFacilityEsDto {

    private String id;

    private String name;

    private String categoryName;

    private String status;
}