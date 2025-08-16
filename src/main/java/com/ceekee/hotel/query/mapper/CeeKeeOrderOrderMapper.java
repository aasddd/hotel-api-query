package com.ceekee.hotel.query.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ceekee.hotel.query.entity.CeeKeeOrderOrder;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@DS("ceekee-b2b-hotelorder")
public interface CeeKeeOrderOrderMapper extends BaseMapper<CeeKeeOrderOrder> {

    List<Long> queryAllOrderNearDayHotelIds(@Param("enterpriseId")Long enterpriseId, @Param("date")LocalDate date);

    List<Long> getDistributionNewHotels(@Param("enterpriseId")Long enterpriseId, @Param("date")LocalDate date, @Param("orderStatusCheckedBookings")List<Integer> orderStatusCheckedBookings);
}
