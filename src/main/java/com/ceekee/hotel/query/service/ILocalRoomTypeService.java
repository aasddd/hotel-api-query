package com.ceekee.hotel.query.service;


import com.ceekee.hotel.query.dto.SupplierHotelMappingModel;
import com.ceekee.hotel.query.dto.room.GetInternalRoomListResDto;
import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;

import java.util.List;

/**
 * 本地放心服务类
 */
public interface ILocalRoomTypeService {

    /**
     * 发送增量的房型数据
     *
     * @param roomTypes          房型列表
     * @param internalRoomTypes  内部房型列表
     * @param hotelMappingModels 酒店映射模型列表
     */
    void fillMissingRoomTypeData(List<RoomTypeInfoDto> roomTypes,
                                        List<GetInternalRoomListResDto> internalRoomTypes,
                                        List<SupplierHotelMappingModel> hotelMappingModels);

}
