package com.ceekee.hotel.query.feign;

import com.ceekee.hotel.query.dto.room.EbkOrderRetainedReq;
import com.ceekee.hotel.query.dto.room.HotelRoomDynamicConfigReq;
import com.ceekee.hotel.query.dto.room.HotelRoomDynamicConfigRes;
import com.ceekee.hotel.query.feign.model.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "hotel-ebk-api", url = "${api.hotel-ebk.url}")
public interface HotelEKBApiClient {


    /**
     * 酒店ebk
     * @param reqDto
     * @return
     */
    @PostMapping("hotel-ebk-config")
    ApiResponse<HotelRoomDynamicConfigRes> hotelEBKConfig(@RequestBody HotelRoomDynamicConfigReq reqDto);


    @PostMapping("hotel/retained/save")
    ApiResponse<Boolean> retainedSave(@RequestBody EbkOrderRetainedReq reqDto);

}
