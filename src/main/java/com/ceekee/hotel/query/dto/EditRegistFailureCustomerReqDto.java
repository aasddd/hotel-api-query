package com.ceekee.hotel.query.dto;

import com.ceekee.hotel.query.dto.base.ApiBaseRequestDto;
import com.ceekee.hotel.query.dto.base.ResponseWrapperDto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;


@EqualsAndHashCode(callSuper = true)
@Data
@Builder
public class EditRegistFailureCustomerReqDto extends ApiBaseRequestDto<ResponseWrapperDto<EditRegistFailureCustomerResDto>> {

    @JsonProperty("Phone")
    private String phone;

    @JsonProperty("SupplierType")
    private Integer supplierType;

    @JsonProperty("Reason")
    private String reason;

}
