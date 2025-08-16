package com.ceekee.hotel.query.service;

import com.ceekee.hotel.query.dto.SupplierHotelMappingModel;
import com.ceekee.hotel.query.dto.room.GetSupplierRoomListReqDto;
import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;

import java.util.List;

public interface ISupplierPriceService {
    List<RoomTypeInfoDto> querySupplierRoomPrice(GetSupplierRoomListReqDto request, SupplierHotelMappingModel supplierHotel);
}
