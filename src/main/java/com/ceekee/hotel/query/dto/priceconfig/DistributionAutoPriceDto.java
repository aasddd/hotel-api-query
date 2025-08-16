package com.ceekee.hotel.query.dto.priceconfig;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分销自动价格配置
 */
@Data
@NoArgsConstructor
public class DistributionAutoPriceDto {

    /**
     * 最低查订比
     */
    private double lowerSearchCheckRadio;

    /**
     * 最高查订比
     */
    private double upperSearchCheckRadio;

    /**
     * 低于查订比的降价
     */
    private double lowerPrice;

    /**
     * 高于查订比的提价
     */
    private double upperPrice;

    /**
     * 价格类型  1 固定值 2 比例
     */
    private int priceType;
}