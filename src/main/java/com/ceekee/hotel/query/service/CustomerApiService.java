package com.ceekee.hotel.query.service;

import com.ceekee.hotel.query.dto.GetCustomerResDto;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.concurrent.CompletableFuture;

/**
 * 客户API服务接口
 */
public interface CustomerApiService {

    /**
     * 获取会员信息
     *
     * @param memberId 会员ID
     * @param minutes 缓存时间（分钟）
     * @return 会员信息
     */
    GetCustomerResDto getCustomer(String memberId, int minutes) throws JsonProcessingException;

    GetCustomerResDto getCustomer(String memberId) throws JsonProcessingException;
}