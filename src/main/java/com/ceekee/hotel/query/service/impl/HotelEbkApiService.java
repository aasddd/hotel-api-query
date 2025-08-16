package com.ceekee.hotel.query.service.impl;

import com.ceekee.hotel.query.dto.SupplierHotelMappingModel;
import com.ceekee.hotel.query.dto.room.EbkOrderRetainedReq;
import com.ceekee.hotel.query.dto.room.HotelRoomDynamicConfigReq;
import com.ceekee.hotel.query.dto.room.HotelRoomDynamicConfigRes;
import com.ceekee.hotel.query.enums.ResponseCodeEnum;
import com.ceekee.hotel.query.exceptions.BusinessException;
import com.ceekee.hotel.query.feign.HotelEKBApiClient;
import com.ceekee.hotel.query.feign.model.ApiResponse;
import com.ceekee.hotel.query.service.IHotelEbkService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HotelEbkApiService implements IHotelEbkService {

    @Autowired
    private HotelEKBApiClient hotelEKBApiClient;
    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public HotelRoomDynamicConfigRes getEbkHotelRoomConfig(SupplierHotelMappingModel selfHotelMapping) {
        if (selfHotelMapping == null) {
            return null;
        }

        HotelRoomDynamicConfigReq req = new HotelRoomDynamicConfigReq();
        req.setSupplierHotelId(Long.parseLong(selfHotelMapping.getSupplierHotelCode()));
        ApiResponse<HotelRoomDynamicConfigRes> result = hotelEKBApiClient.hotelEBKConfig(req);
        if (result == null || result.getData() == null) {
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "查询HotelRoomDynamic异常:" + selfHotelMapping.getSupplierHotelCode());
        }
        return result.getData();
    }

    @Override
    public Boolean ebkOrderRetainedSave(EbkOrderRetainedReq reqDto) throws JsonProcessingException {
        ApiResponse<Boolean> result =  hotelEKBApiClient.retainedSave(reqDto);
        if (result == null || result.getData() == null) {
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "ebkOrderRetainedSave保存失败" + objectMapper.writeValueAsString(reqDto));
        }
        return result.getData();
    }
}
