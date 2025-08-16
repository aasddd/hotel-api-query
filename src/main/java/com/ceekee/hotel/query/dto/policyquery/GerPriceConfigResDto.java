package com.ceekee.hotel.query.dto.policyquery;

import com.ceekee.hotel.query.dto.base.BaseResponse;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 价格配置响应DTO
 * 改写说明：将C#的GerPriceConfigResDto转换为Java实现
 */
@Data
@NoArgsConstructor
public class GerPriceConfigResDto extends BaseResponse {

    /**
     * 底价规则列表
     */
    private List<FloorPriceRuleDto> floorPriceRule;

    /**
     * 定价规则列表
     */
    private List<PricingRuleDto> pricingRule;
}