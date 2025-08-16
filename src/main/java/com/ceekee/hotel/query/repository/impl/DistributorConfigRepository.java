package com.ceekee.hotel.query.repository.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.entity.DistributorConfig;
import com.ceekee.hotel.query.mapper.DistributorConfigMapper;
import com.ceekee.hotel.query.repository.IDistributorConfigRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class DistributorConfigRepository extends ServiceImpl<DistributorConfigMapper, DistributorConfig> implements IDistributorConfigRepository {

    @Autowired
    private ICacheService cacheService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public DistributorConfig getDistributorConfigV2(Long ckccId) throws JsonProcessingException {
        String key = "DistributionHotel:Config:V2:" + ckccId;
        String cache = cacheService.get(key);
        if(StrUtil.isBlank(cache)) {
            DistributorConfig config = baseMapper.getDistributorConfigV2(ckccId);
            cacheService.set(key, objectMapper.writeValueAsString(config), 12, TimeUnit.HOURS);
            return config;
        }else {
            return objectMapper.readValue(cache, DistributorConfig.class);
        }
    }
}
