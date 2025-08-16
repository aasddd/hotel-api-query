package com.ceekee.hotel.query.dto.enterprise;

import com.ceekee.hotel.query.dto.BaseRequestDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class GetEnterpriseConfigListByConfigTypeReqDto extends BaseRequestDto {

    /**
     * 配置类型
     */
    private List<EnterpriseGlobalConfigType> configTypeList;

    /**
     * 企业id
     */
    private Long enterpriseId = 0L;

}
