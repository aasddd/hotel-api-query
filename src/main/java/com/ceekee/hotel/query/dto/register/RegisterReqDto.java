package com.ceekee.hotel.query.dto.register;

import com.ceekee.hotel.query.dto.BaseRequestDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RegisterReqDto extends BaseRequestDto {

    /**
     * 供应商类型
     */
    @JsonProperty("SupplierType")
    private int supplierType;

    /**
     * 手机号
     */
    @JsonProperty("Phone")
    private String phone;

    /**
     * 客户id
     */
    @JsonProperty("CKCCId")
    private Long cKCCId;

}
