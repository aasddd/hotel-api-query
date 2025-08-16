package com.ceekee.hotel.query.service.impl;


import com.ceekee.hotel.query.dto.GetCustomerResDto;
import com.ceekee.hotel.query.dto.PublicConfigureModel;
import com.ceekee.hotel.query.service.IRequestDataCacheApiService;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 请求数据缓存API服务实现类
 */
@Service
public class RequestDataCacheApiService implements IRequestDataCacheApiService {

    private final Map<String, PublicConfigureModel> publicConfigureCache = new ConcurrentHashMap<>();
    private final Map<String, GetCustomerResDto> customerCache = new ConcurrentHashMap<>();

    private final Duration defaultExpiration = Duration.ofHours(1);

    @Override
    public void addPublicConfigureData(String key, PublicConfigureModel value, Duration expiration) {
        publicConfigureCache.put(key, value);
        // 在实际实现中，应使用支持过期时间的缓存库，如Caffeine或Redis
    }

    @Override
    public PublicConfigureModel getPublicConfigureData(String key) {
        return publicConfigureCache.get(key);
    }

    @Override
    public void initPublicConfigureData(Map<String, PublicConfigureModel> value) {
        publicConfigureCache.putAll(value);
    }

    @Override
    public void addCustomerData(String key, GetCustomerResDto value, Duration expiration) {
        Duration actualExpiration = (expiration != null) ? expiration : Duration.ofMinutes(30);
        customerCache.put(key, value);
        // 在实际实现中，应使用支持过期时间的缓存库，如Caffeine或Redis
    }

    @Override
    public GetCustomerResDto getCustomerData(String key) {
        return customerCache.get(key);
    }
}
