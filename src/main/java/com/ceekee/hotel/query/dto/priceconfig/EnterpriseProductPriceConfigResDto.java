package com.ceekee.hotel.query.dto.priceconfig;

import com.ceekee.hotel.query.enums.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 企业产品价格配置
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnterpriseProductPriceConfigResDto {

    /**
     * 自增Id
     */
    private Long id;

    /**
     * 企业Id
     */
    private Long enterpriseId;

    /**
     * 产品类型
     */
    private Integer productType;

    /**
     * 是否国际产品
     */
    private boolean isInternational;

    /**
     * 产品政策类型
     */
    private Integer policyType;

    /**
     * 卖价参考标准 1.成本价 2.门市价
     */
    private Integer chargeStandard;

    /**
     * 卖价计费类型 1.现金 2.比例
     */
    private Integer chargeType;

    /**
     * 卖价计费金额
     */
    private BigDecimal chargeAmount;

    /**
     * 发票类型
     */
    private Integer invoiceType;

    /**
     * 创建人
     */
    private String createName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改人
     */
    private String updateName = "";

    /**
     * 修改时间
     */
    private LocalDateTime updateTime = LocalDateTime.of(1900, 1, 1, 0, 0, 0);
}


