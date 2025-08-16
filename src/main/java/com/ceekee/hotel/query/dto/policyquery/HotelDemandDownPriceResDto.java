package com.ceekee.hotel.query.dto.policyquery;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 酒店需求降价响应DTO
 * 改写说明：将C#的HotelDemandDownPriceResDto转换为Java实现，避免使用内部类
 */
@Data
@NoArgsConstructor
public class HotelDemandDownPriceResDto {

    /**
     * 酒店需求降价列表
     */
    private List<HotelDemandDownPriceModel> hotelDemandDownPriceList;
}