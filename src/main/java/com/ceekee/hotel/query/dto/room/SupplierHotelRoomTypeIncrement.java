package com.ceekee.hotel.query.dto.room;

import lombok.Data;

import java.util.List;

@Data
public class SupplierHotelRoomTypeIncrement {
    private String supplierHotelId;
    private Long hotelId;
    private Integer supplierType;
    private List<String> roomTypeIds;
}