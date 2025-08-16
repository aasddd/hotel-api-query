package com.ceekee.hotel.query.repository.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.common.HotelHelper;
import com.ceekee.hotel.query.entity.CeeKeeOrderOrder;
import com.ceekee.hotel.query.enums.HotelOrderStatusEnum;
import com.ceekee.hotel.query.mapper.CeeKeeOrderOrderMapper;
import com.ceekee.hotel.query.repository.ICeeKeeOrderOrderRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@DS("ceekee-b2b-hotelorder")
@Service
public class CeeKeeOrderOrderRepository extends ServiceImpl<CeeKeeOrderOrderMapper, CeeKeeOrderOrder> implements ICeeKeeOrderOrderRepository {

    @Autowired
    private ICacheService cacheService;

    @Autowired
    private ObjectMapper objectMapper;


    public List<Integer> orderStatusCheckedBookings = Arrays.asList(
            HotelOrderStatusEnum.P3.getValue(),
            HotelOrderStatusEnum.P4.getValue(),
            HotelOrderStatusEnum.P5.getValue(),
            HotelOrderStatusEnum.T2.getValue(),
            HotelOrderStatusEnum.T3.getValue(),
            HotelOrderStatusEnum.H.getValue(),
            HotelOrderStatusEnum.S3.getValue(),
            HotelOrderStatusEnum.S4.getValue(),
            HotelOrderStatusEnum.L.getValue()
    );

    @Override
    public boolean isNearDayHotelOrderExist(Long enterpriseId, Long hotelId, int nearDays) throws JsonProcessingException {
        String cacheKey = "hotelApi:IsNearDayHotelOrderExist:" + enterpriseId + ":" + nearDays;
        String cache = cacheService.get(cacheKey);
        if (StrUtil.isBlank(cache)) {
            LocalDate date = LocalDate.now().minusDays(nearDays);
            List<Long> hotelIds = baseMapper.queryAllOrderNearDayHotelIds(enterpriseId, date);
            cacheService.set(cacheKey, objectMapper.writeValueAsString(nearDays), HotelHelper.getTodayLeftSeconds(), TimeUnit.SECONDS);
            return hotelIds.contains(hotelId);
        } else {
            List<Long> hotelIds = objectMapper.readValue(cache, new TypeReference<>() {
            });
            return hotelIds.contains(hotelId);
        }
    }
    @Override
    public List<Long> getDistributionNewHotels(Long enterpriseId, int nearDays) throws JsonProcessingException {
        String cacheKey = "hotelApi:DistributionNewHotel:" + enterpriseId + ":" + nearDays;
        String cache = cacheService.get(cacheKey);
        if (StrUtil.isBlank(cache)) {
            LocalDate date = LocalDate.now().minusDays(nearDays);
            List<Long> hotelIds = baseMapper.getDistributionNewHotels(enterpriseId, date, orderStatusCheckedBookings);
            cacheService.set(cacheKey, objectMapper.writeValueAsString(nearDays), 60, TimeUnit.MINUTES);
            return hotelIds;
        } else {
            return objectMapper.readValue(cache, new TypeReference<>() {
            });
        }
    }
}
