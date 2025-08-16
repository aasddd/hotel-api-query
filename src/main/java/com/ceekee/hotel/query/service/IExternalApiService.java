package com.ceekee.hotel.query.service;

import com.ceekee.hotel.query.dto.policyquery.*;
import com.ceekee.hotel.query.dto.priceconfig.DistributionPriceConfigResDto;
import com.ceekee.hotel.query.dto.room.GetInternalRoomListResDto;
import com.ceekee.hotel.query.dto.room.SupplierHotelRoomTypeIncrementReq;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

/**
 * external 接口服务类
 */
public interface IExternalApiService {
    void saveIncrementDataList(SupplierHotelRoomTypeIncrementReq req);

    List<GetInternalRoomListResDto> gerRoomListAsync(Long hotelId);

    DistributionPriceConfigResDto getDistributionPriceConfig(DistributionPriceConfigReqDto configReq, Boolean isFromCreateJob) throws JsonProcessingException;

    List<NoOrderSupplierMember> getNoOrderSupplierMember(GetNoOrderSupplierMembersReqDto noOrderMemberReq);

    GerPriceConfigResDto gerPriceConfig(Long customerId, Long hotelId, Integer customerType, Long cityCode) throws JsonProcessingException;

    Long distributionHotelSearchCount(Long enterpriseId, Long hotelId, Integer days);

    EnterpriseHotelMetricsResDto distributionHotelMetrics(Long enterpriseId, Long hotelId) throws JsonProcessingException;
}