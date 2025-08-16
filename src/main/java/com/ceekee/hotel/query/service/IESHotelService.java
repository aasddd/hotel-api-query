package com.ceekee.hotel.query.service;


import com.ceekee.hotel.query.dto.GetEsHotelSearch;
import com.ceekee.hotel.query.dto.HotelInfoEsDto;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.time.LocalDateTime;

/**
 * ES酒店信息服务接口
 */
public interface IESHotelService {

    /**
     * 获取ES酒店记录转换成可使用数据类型
     *
     * @param hotelId 酒店ID
     * @return 酒店信息
     */
    HotelInfoEsDto getEsHotelInfo(Long hotelId) throws JsonProcessingException;

    /**
     * 根据酒店ID和销售日期获取酒店搜索信息
     *
     * @param hotelId  酒店ID
     * @param saleDate 销售日期
     * @return 酒店搜索信息
     */
    GetEsHotelSearch getHotelSearch(Long hotelId, LocalDateTime saleDate);

}