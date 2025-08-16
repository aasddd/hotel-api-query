package com.ceekee.hotel.query.dto.policyquery;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 底价规则DTO
 * 改写说明：将C#的FloorPriceRuleDto转换为Java实现
 */
@Data
@NoArgsConstructor
public class FloorPriceRuleDto {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 分销/企业ID
     */
    private Long customerId;

    /**
     * 供应商类型
     */
    private Integer supplierType;

    /**
     * 票据/取消政策/供应商（0，票据；1，取消政策；2，供应商；3，价格类型倾斜）
     */
    private Integer costCfgGroup;

    /**
     * 供应商提供的票据类型（0，无票；1，普票；2，专三；3，专六）
     * 供应商提供的取消政策类型（0，限时取消；1，免费取消；2，不可取消）
     * 价格类型倾斜（0，分销价；1，会员价；2，自营；3，协议价）
     */
    private Integer costCfgType;

    /**
     * 输出票据类型（0，无票；1，普票；2，专三；3，专六）
     * 输出取消政策类型（0，限时取消；1，免费取消；2，不可取消）
     * 价格类型倾斜（0，分销价；1，会员价；2，自营；3，协议价）
     */
    private Integer outCostCfgType;

    /**
     * 输出票据类型/输出政策类型/加价 OR 加点 类型（0，加点；1，加价）
     */
    private Integer costCfgCondition;

    /**
     * 加价/加点值（统一按照101，即加点1%；98，即加点-2%）
     */
    private BigDecimal costCfgValue;

    /**
     * 多晚
     */
    private String multNight;
}
