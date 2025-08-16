package com.ceekee.hotel.query.service.impl;

import cn.hutool.core.util.StrUtil;
import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.dto.policyquery.*;
import com.ceekee.hotel.query.dto.priceconfig.DistributionPriceConfigResDto;
import com.ceekee.hotel.query.dto.room.GetInternalRoomListReqDto;
import com.ceekee.hotel.query.dto.room.GetInternalRoomListResDto;
import com.ceekee.hotel.query.dto.room.SupplierHotelRoomTypeIncrementReq;
import com.ceekee.hotel.query.enums.ResponseCodeEnum;
import com.ceekee.hotel.query.exceptions.BusinessException;
import com.ceekee.hotel.query.feign.ExternalApiClient;
import com.ceekee.hotel.query.feign.model.ApiResponse;
import com.ceekee.hotel.query.service.IExternalApiService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ExternalApiService implements IExternalApiService {

    @Autowired
    private ExternalApiClient externalApiClient;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ICacheService cacheService;


    @Override
    public void saveIncrementDataList(SupplierHotelRoomTypeIncrementReq req) {
        ApiResponse<?> result = externalApiClient.saveIncrementDataList(req);
        if (result == null || result.getData() == null) {
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "saveIncrementDataList异常:" + req);
        }
    }

    @Override
    public List<GetInternalRoomListResDto> gerRoomListAsync(Long hotelId) {
        GetInternalRoomListReqDto reqDto = new GetInternalRoomListReqDto();
        reqDto.setHotelId(hotelId);
        ApiResponse<List<GetInternalRoomListResDto>> result = externalApiClient.roomInfos(reqDto);
        if (result == null) {
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "查询hotel/roomInfos异常:" + reqDto);
        }
        return result.getData();
    }

    @Override
    public DistributionPriceConfigResDto getDistributionPriceConfig(DistributionPriceConfigReqDto req, Boolean isFromCreateJob) throws JsonProcessingException {
        String key = "hotelApi:DistributionPrice:" + req.getEnterpriseId() + ":" + req.getHotelId() + ":" + isFromCreateJob;
        String cache = cacheService.get(key);
        if (StrUtil.isBlank(cache)) {
            ApiResponse<DistributionPriceConfigResDto> result = externalApiClient.priceControlConfig(req);
            if (result == null) {
                return null;
            }
            cacheService.set(key, objectMapper.writeValueAsString(result.getData()), 5, TimeUnit.MINUTES);
            return result.getData();
        } else {
            return objectMapper.readValue(cache, DistributionPriceConfigResDto.class);
        }
    }

    @Override
    public List<NoOrderSupplierMember> getNoOrderSupplierMember(GetNoOrderSupplierMembersReqDto noOrderMemberReq) {
        ApiResponse<List<NoOrderSupplierMember>> result = externalApiClient.getNoOrderSupplierMember(noOrderMemberReq);
        if (result == null || result.getData() == null) {
            return null;
        }
        return result.getData();
    }

    /**
     * 获取底价和定价规则配置
     * @param customerId
     * @param hotelId
     * @param customerType
     * @param cityCode
     * @return
     * @throws JsonProcessingException
     */
    @Override
    public GerPriceConfigResDto gerPriceConfig(Long customerId, Long hotelId, Integer customerType, Long cityCode) throws JsonProcessingException {
        String cacheKey = String.format("hotelApi:priceRuleV2:%d:%d:%d", customerId, hotelId, customerType);
        String cache = cacheService.get(cacheKey);
        if(StrUtil.isNotBlank(cache)){
            return objectMapper.readValue(cache, GerPriceConfigResDto.class);
        }
        GerPriceConfigReqDto reqDto = GerPriceConfigReqDto.builder()
                .customerId(customerId)
                .customerType(customerType)
                .hotelId(hotelId)
                .cityCode(cityCode)
                .build();
        ApiResponse<GerPriceConfigResDto> result = externalApiClient.gerPriceConfig(reqDto);
        if (result == null || result.getData() == null) {
            return null;
        }
        cacheService.set(cacheKey, objectMapper.writeValueAsString(result.getData()), 10, TimeUnit.MINUTES);
        return result.getData();
    }

    /**
     * 获取企业酒店跟踪记录数
     * @param enterpriseId
     * @param hotelId
     * @param days
     * @return
     */
    @Override
    public Long distributionHotelSearchCount(Long enterpriseId, Long hotelId, Integer days)  {
        String cacheKey = String.format("hotelApi:hotelSearchCount:%d:%d:%d", enterpriseId, hotelId, days);
        String cache = cacheService.get(cacheKey);
        if(StrUtil.isNotBlank(cache)){
            return Long.valueOf(cache);
        }
        TrackSearchReqDto reqDto = TrackSearchReqDto.builder()
                .enterpriseId(enterpriseId)
                .hotelId(hotelId)
                .days(days)
                .build();
        ApiResponse<Long> result = externalApiClient.distributionHotelSearchCount(reqDto);
        if (result == null || result.getData() == null) {
            return null;
        }
        cacheService.set(cacheKey, result.getData().toString(), 60, TimeUnit.MINUTES);
        return result.getData();
    }
    /**
     * 获取企业酒店跟踪记录数
     * @param enterpriseId
     * @param hotelId
     * @return
     */
    @Override
    public EnterpriseHotelMetricsResDto distributionHotelMetrics(Long enterpriseId, Long hotelId) throws JsonProcessingException {
        String cacheKey = String.format("hotelApi:distributionHotelMetrics:%d:%d", enterpriseId, hotelId);
        String cache = cacheService.get(cacheKey);
        if(StrUtil.isNotBlank(cache)){
            return objectMapper.readValue(cache, EnterpriseHotelMetricsResDto.class);
        }
        EnterpriseHotelMetricsReqDto reqDto = EnterpriseHotelMetricsReqDto.builder()
                .enterpriseId(enterpriseId)
                .hotelId(hotelId)
                .build();
        ApiResponse<EnterpriseHotelMetricsResDto> result = externalApiClient.distributionHotelMetrics(reqDto);
        if (result == null || result.getData() == null) {
            return null;
        }
        cacheService.set(cacheKey, objectMapper.writeValueAsString(result.getData()), 60, TimeUnit.MINUTES);
        return result.getData();
    }
}
