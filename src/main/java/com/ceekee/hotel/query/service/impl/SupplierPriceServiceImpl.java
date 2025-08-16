package com.ceekee.hotel.query.service.impl;

import com.ceekee.hotel.query.dto.SupplierHotelMappingModel;
import com.ceekee.hotel.query.dto.room.GetSupplierRoomListReqDto;
import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;
import com.ceekee.hotel.query.service.ISupplierPriceService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierPriceServiceImpl implements ISupplierPriceService {
    @Override
    public List<RoomTypeInfoDto> querySupplierRoomPrice(GetSupplierRoomListReqDto request, SupplierHotelMappingModel supplierHotel) {
        return List.of();
    }
}
