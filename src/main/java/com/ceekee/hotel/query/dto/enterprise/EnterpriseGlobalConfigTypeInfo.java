package com.ceekee.hotel.query.dto.enterprise;

import com.ceekee.hotel.query.enums.EnterpriseGlobalConfigEnum;
import com.ceekee.hotel.query.enums.ProductEnum;
import com.ceekee.hotel.query.enums.RefundTypeEnum;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EnterpriseGlobalConfigTypeInfo {

    /**
     * 配置类型
     */
    private Integer configType = EnterpriseGlobalConfigEnum.NONE.getValue();

    /**
     * 产品类型
     */
    private Integer productType = ProductEnum.NONE.getValue();

    /**
     * 配置项值
     */
    private String configValue = "";

    /**
     *
     */
    private Boolean isValid = false;

    /**
     *
     */
    private Boolean isInternational = false;

    /**
     *
     */
    private Long id = 0L;

    /**
     * 退款操作类型(当配置的是超标自付，1-优先退公司的钱 2-优先退个人支付的金额 3-按比例退款)
     */
    private Integer refundType;
}
