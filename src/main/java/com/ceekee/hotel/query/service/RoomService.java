package com.ceekee.hotel.query.service;

import com.ceekee.hotel.query.dto.GetRoomListReqDto;
import com.ceekee.hotel.query.dto.GetRoomListResDto;
import com.ceekee.hotel.query.enums.HotelProductTypeEnum;

/**
 * 房型服务接口
 */
public interface RoomService {

    /**
     * 获取房型价格列表
     *
     * @param req              请求参数
     * @param hotelProductType 酒店产品类型
     * @return 房型价格列表
     */
    GetRoomListResDto getRoomPriceList(GetRoomListReqDto req, HotelProductTypeEnum hotelProductType);
}
