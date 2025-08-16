package com.ceekee.hotel.query.dto.enterprise;

import com.ceekee.hotel.query.enums.EnterpriseGlobalConfigEnum;
import com.ceekee.hotel.query.enums.ProductEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EnterpriseGlobalConfigType {

    /**
     * 配置类型
     */
    private Integer configType = EnterpriseGlobalConfigEnum.NONE.getValue();

    /**
     * 产品类型
     */
    private Integer productType = ProductEnum.NONE.getValue();
}
