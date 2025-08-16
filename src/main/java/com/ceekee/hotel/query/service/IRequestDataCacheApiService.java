package com.ceekee.hotel.query.service;


import com.ceekee.hotel.query.dto.GetCustomerResDto;
import com.ceekee.hotel.query.dto.PublicConfigureModel;

import java.time.Duration;
import java.util.Map;

/**
 * 请求数据缓存API服务接口
 */
public interface IRequestDataCacheApiService {

    /**
     * 添加公共配置数据
     *
     * @param key        键
     * @param value      值
     * @param expiration 过期时间
     */
    void addPublicConfigureData(String key, PublicConfigureModel value, Duration expiration);

    /**
     * 获取公共配置数据
     *
     * @param key 键
     * @return 公共配置数据
     */
    PublicConfigureModel getPublicConfigureData(String key);

    /**
     * 初始化公共配置数据
     *
     * @param value 配置数据字典
     */
    void initPublicConfigureData(Map<String, PublicConfigureModel> value);

    /**
     * 添加客户数据
     *
     * @param key        键
     * @param value      值
     * @param expiration 过期时间
     */
    void addCustomerData(String key, GetCustomerResDto value, Duration expiration);

    /**
     * 获取客户数据
     *
     * @param key 键
     * @return 客户数据
     */
    GetCustomerResDto getCustomerData(String key);
}