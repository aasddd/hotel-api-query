package com.ceekee.hotel.query.dto.policyquery;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 分销免费退配置
 * 改写说明：将C#的DistributionFreeCancelModel转换为Java实现
 */
@Data
@NoArgsConstructor
public class DistributionFreeCancelModel {

    /**
     * 企业ID
     */
    private Long enterpriseId;

    /**
     * 调价值
     */
    private BigDecimal value;
}