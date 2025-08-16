package com.ceekee.hotel.query.dto.policyquery;


import com.ceekee.hotel.query.dto.base.BaseResponse;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 企业酒店指标响应DTO
 * 改写说明：将C#的EnterpriseHotelMetricsResDto转换为Java实现
 */
@Data
@NoArgsConstructor
public class EnterpriseHotelMetricsResDto extends BaseResponse {

    /**
     * 企业ID
     */
    private Long enterpriseId;

    /**
     * 企业近7天酒店平均查价次数
     */
    private Double enterpriseAvgQueryTimes7d;

    /**
     * 酒店ID
     */
    private Long hotelId;

    /**
     * 企业、酒店近7天平均查价次数
     */
    private Double hotelAvgQueryTimes7d;

    /**
     * 调价查价数
     */
    private Double adjustedQueryCount;

    /**
     * 调价可订数
     */
    private Double adjustedBookableCount;

    /**
     * 数据插入日期 (yyyy-MM-dd)
     */
    private String insertDate;

    /**
     * 是否变价 (0: 未变价, 1: 已变价)
     */
    private Integer isPriceChanged;
}