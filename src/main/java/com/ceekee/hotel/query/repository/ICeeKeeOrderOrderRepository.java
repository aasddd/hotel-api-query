package com.ceekee.hotel.query.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.aspectj.weaver.Lint;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ICeeKeeOrderOrderRepository {

    boolean isNearDayHotelOrderExist(Long enterpriseId, Long hotelId, int nearDays) throws JsonProcessingException;

    List<Long> getDistributionNewHotels(Long enterpriseId, int nearDays) throws JsonProcessingException;
}