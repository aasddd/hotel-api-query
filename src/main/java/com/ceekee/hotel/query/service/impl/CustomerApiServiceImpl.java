package com.ceekee.hotel.query.service.impl;

import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.dto.GetCustomerReqDto;
import com.ceekee.hotel.query.dto.GetCustomerResDto;
import com.ceekee.hotel.query.enums.ResponseCodeEnum;
import com.ceekee.hotel.query.exceptions.BusinessException;
import com.ceekee.hotel.query.feign.CommonBusinessApiClient;
import com.ceekee.hotel.query.feign.model.ApiResponse;
import com.ceekee.hotel.query.service.CustomerApiService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 客户API服务实现类
 */
@Slf4j
@Service
public class CustomerApiServiceImpl implements CustomerApiService {

    @Autowired
    private RequestDataCacheApiService requestDataApiService;
    @Autowired
    private ICacheService cacheService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private CommonBusinessApiClient commonBusinessApiClient;

    /**
     * 获取会员信息
     *
     * @param memberId 会员ID
     * @param minutes 缓存时间（分钟），默认10分钟
     * @return 会员信息
     * @throws BusinessException 当未查询到会员信息时抛出
     */
    public GetCustomerResDto getCustomer(String memberId, int minutes) throws JsonProcessingException {
        if (minutes <= 0) {
            minutes = 10;
        }
        // 缓存key慎改，和innerservice、commonapi保持一致
        String cacheKey = String.format("GetCustomerV2:%s", memberId);

        // 首先尝试从请求数据缓存中获取
        GetCustomerResDto customerRes = requestDataApiService.getCustomerData(cacheKey);
        if (customerRes != null) {
            return customerRes;
        }
        String cacheValue = cacheService.get(cacheKey);
        if(cacheValue == null) {
            GetCustomerReqDto req = new GetCustomerReqDto();
            req.setMemberId(memberId);
            // 调用API获取会员信息
            ApiResponse<GetCustomerResDto> result = commonBusinessApiClient.getCustomerById(req);

            if (result == null || result.getData() == null) {
                throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "未查询到会员的信息 :" +objectMapper.writeValueAsString(result));
            }

            return result.getData();
        }else {
            cacheService.expire(cacheKey,  minutes, TimeUnit.MINUTES);
            customerRes = objectMapper.readValue(cacheValue, GetCustomerResDto.class);
        }

        // 将结果添加到请求数据缓存中
        requestDataApiService.addCustomerData(cacheKey, customerRes, null);

        return customerRes;
    }

    /**
     * 获取会员信息（使用默认缓存时间10分钟）
     *
     * @param memberId 会员ID
     * @return 会员信息
     */
    @Override
    public GetCustomerResDto getCustomer(String memberId) throws JsonProcessingException {
        return getCustomer(memberId, 10);
    }
}
