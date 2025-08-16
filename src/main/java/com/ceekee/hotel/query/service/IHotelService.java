package com.ceekee.hotel.query.service;


import com.ceekee.hotel.query.dto.HotelInfoDto;
import com.ceekee.hotel.query.enums.PlatEnum;

/**
 * 酒店服务接口
 */
public interface IHotelService {

    /**
     * 获取酒店信息
     *
     * @param hotelId    酒店ID
     * @param hasPicture 是否包含图片
     * @param hasMapping 是否包含映射信息
     * @param platEnum   平台枚举
     * @param memberId   会员ID
     * @param isForPrice 是否用于价格查询
     * @return 酒店信息
     */
    HotelInfoDto getHotelInfo(long hotelId, boolean hasPicture, boolean hasMapping,
                                                 PlatEnum platEnum, long memberId, boolean isForPrice);

    boolean isRoomInferiorityHour();
}