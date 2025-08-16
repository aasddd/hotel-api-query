package com.ceekee.hotel.query.service;

import com.ceekee.hotel.query.dto.SupplierHotelMappingModel;
import com.ceekee.hotel.query.dto.room.EbkOrderRetainedReq;
import com.ceekee.hotel.query.dto.room.HotelRoomDynamicConfigRes;
import com.fasterxml.jackson.core.JsonProcessingException;

/**
 * 酒店EBK服务接口
 */
public interface IHotelEbkService {
    /**
     * 获取酒店EBK对于房型自动库存，自动跟进相关配置
     *
     * @param selfHotelMapping 供应商酒店映射信息
     * @return 酒店房间动态配置信息
     */
    HotelRoomDynamicConfigRes getEbkHotelRoomConfig(SupplierHotelMappingModel selfHotelMapping);

    /**
     * ebk酒店订单取消订单 退订 金额留存处理
     *
     * @param reqDto 请求参数
     * @return 处理结果
     */
    Boolean ebkOrderRetainedSave(EbkOrderRetainedReq reqDto) throws JsonProcessingException;
}