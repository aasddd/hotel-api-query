package com.ceekee.hotel.query.dto.priceconfig;

import com.ceekee.hotel.query.enums.IncrementTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 企业增值产品价格配置
 */
@Data
@NoArgsConstructor
public class EnterpriseIncrementPriceConfigResDto {

    /**
     * 自增Id
     */
    private Long id;

    /**
     * 企业产品价格配置ID
     */
    private Long enterpriseProductPriceConfigId;

    /**
     * 增值产品类型
     */
    private Integer incrementType;

    /**
     * 增值产品Id，对应增值产品表、保险表
     */
    private Long incrementId;

    /**
     * 是否默认选中
     */
    private boolean isSelect;

    /**
     * 是否默认购买
     */
    private boolean isBuy;

    /**
     * 配置价格
     */
    private BigDecimal price;

    /**
     * 增值产品名称
     */
    private String incrementName;

    /**
     * 增值产品成本
     */
    private BigDecimal cost;
}

