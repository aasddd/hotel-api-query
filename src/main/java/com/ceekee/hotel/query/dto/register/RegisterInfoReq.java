package com.ceekee.hotel.query.dto.register;

import com.ceekee.hotel.query.dto.BaseRequestDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RegisterInfoReq extends BaseRequestDto {

    @JsonProperty("SupplierType")
    private Integer supplierType;

    @JsonProperty("PhoneNumber")
    private String phoneNumber;

}
