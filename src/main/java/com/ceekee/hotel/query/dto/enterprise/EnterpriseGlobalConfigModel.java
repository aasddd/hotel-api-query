package com.ceekee.hotel.query.dto.enterprise;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 企业全局配置
 */
@Data
@NoArgsConstructor
public class EnterpriseGlobalConfigModel {

    private Long id;

    /**
     * 企业id
     */
    private Long enterpriseId;

    /**
     * 配置名称
     */
    private String configName;

    /**
     * 配置类型(1-超标自付 2-出差单设置 3-提前预订设置)
     */
    private Integer configType;

    /**
     * 退款操作类型(当配置的是超标自付,1-优先退公司的钱 2-优先退个人支付的金额 3-按比例退款)
     */
    private Integer refundType;

    /**
     * 应用的产品线
     */
    private Integer productType;

    /**
     * 是否有效(0无效 1有效)
     */
    private Boolean isValid;

    private LocalDateTime updateDatetime;

    private String updateName;

    private String createName;

    private LocalDateTime createDatetime;

    /**
     * 配置值
     */
    private String configValue;

    /**
     * 是否国际
     */
    private Boolean isInternational;
}