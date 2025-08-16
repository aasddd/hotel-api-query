package com.ceekee.hotel.query.dto.policyquery;


import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 价格范围模型
 * 改写说明：将C#的内部类PriceRange转换为独立的Java类
 */
@Data
@NoArgsConstructor
public class PriceRangeModel {

    /**
     * 最小价格
     */
    private Integer minPrice;

    /**
     * 最大价格
     */
    private Integer maxPrice;
}