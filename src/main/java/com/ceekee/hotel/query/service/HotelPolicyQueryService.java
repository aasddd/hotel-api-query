package com.ceekee.hotel.query.service;

import com.ceekee.hotel.query.dto.GetCustomerResDto;
import com.ceekee.hotel.query.dto.GetRoomListReqDto;
import com.ceekee.hotel.query.dto.HotelInfoDto;
import com.ceekee.hotel.query.dto.SupplierHotelMappingModel;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigResDto;
import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.math.BigDecimal;
import java.util.List;

public interface HotelPolicyQueryService {
    List<RoomTypeInfoDto> queryRoomsAndPolicies(GetRoomListReqDto req,
                                                GetCustomerResDto customerInfo,
                                                List<SupplierHotelMappingModel> hotelMappings,
                                                boolean isDistribution,
                                                HotelInfoDto hotelInfo,
                                                BigDecimal timeOutOfSeconds,
                                                GetEnterprisePriceConfigResDto priceConfig,
                                                String guid) throws JsonProcessingException;
}
