package com.ceekee.hotel.query.dto.priceconfig;

import com.ceekee.hotel.query.enums.ChargeTypeEnum;
import com.ceekee.hotel.query.enums.ServicePriceStandardEnum;
import com.ceekee.hotel.query.enums.ServicePriceTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 企业服务费配置
 */
@Data
@NoArgsConstructor
public class EnterpriseServicePriceConfigResDto {

    /**
     * 自增Id
     */
    private Long id;

    /**
     * 企业产品价格配置ID
     */
    private Long enterpriseProductPriceConfigId;

    /**
     * 服务费类型
     */
    private Integer servicePriceType;

    /**
     * 服务费计费标准
     */
    private Integer chargeStandard;

    /**
     * 服务费计费类型 1.现金 2.比例
     */
    private Integer chargeType;

    /**
     * 服务费金额
     */
    private BigDecimal chargeAmount;
}
