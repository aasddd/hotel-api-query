package com.ceekee.hotel.query.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ceekee.hotel.query.entity.DistributorConfig;
import org.apache.ibatis.annotations.Param;

public interface DistributorConfigMapper extends BaseMapper<DistributorConfig> {
    DistributorConfig getDistributorConfigV2(@Param("partnerId") Long ckccId);
}
