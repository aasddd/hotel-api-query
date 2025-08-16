package com.ceekee.hotel.query.dto.policyquery;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 房间推荐配置响应DTO
 * 改写说明：将C#的RoomRecommendConfigResDto转换为Java实现
 */
@Data
@NoArgsConstructor
public class RoomRecommendConfigResDto {

    /**
     * 企业ID
     */
    private Long enterpriseId;

    /**
     * 引导标签
     */
    private String guideTag;

    /**
     * 潜在收益率上限
     */
    private BigDecimal potentialYieldCeiling;

    /**
     * 价格类型（1，以差标为基准；2，以差标使用率为基准）
     */
    private Integer priceType;

    /**
     * 定价类型（1，按差标定价；2，按差标使用率为定价）
     */
    private Integer pricingType;

    /**
     * 加减值（金额，整数；百分比，小数，精确到0.1%）
     */
    private BigDecimal pricingValue;

    /**
     * 加减类型（1，金额；2，百分比）
     */
    private Integer pricingValueType;

    /**
     * 范围优先级
     */
    private String rangePriority;

    /**
     * 范围内取值顺序类型（1，降序；2，升序）
     */
    private Integer rangeSorted;

    /**
     * 是否允许超差标(0，否；1，是)
     */
    private Integer exceedEvecStand = 0;
}