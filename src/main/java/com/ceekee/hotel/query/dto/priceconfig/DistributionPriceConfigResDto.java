package com.ceekee.hotel.query.dto.priceconfig;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分销价格配置响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DistributionPriceConfigResDto {

    /**
     * 底价配置
     */
    private List<PriceConfigInfo> basicPriceList;

    /**
     * 查价配置
     */
    private List<PriceConfigInfo> queryPriceList;

}