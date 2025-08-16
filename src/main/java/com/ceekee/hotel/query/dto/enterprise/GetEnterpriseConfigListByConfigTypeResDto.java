package com.ceekee.hotel.query.dto.enterprise;

import lombok.Data;
import java.util.List;

@Data
public class GetEnterpriseConfigListByConfigTypeResDto {

    /**
     * 配置类型
     */
    private List<EnterpriseGlobalConfigTypeInfo> configTypeList;
}
