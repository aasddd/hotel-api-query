package com.ceekee.hotel.query.dto;


import com.ceekee.hotel.query.dto.base.ApiBaseRequestDto;
import com.ceekee.hotel.query.dto.base.ResponseWrapperDto;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class AddSupplierMemberReqDto extends ApiBaseRequestDto<ResponseWrapperDto<Boolean>> {

    /**
     * 供应商会员关联关系自增Id
     */
    @JsonProperty("ContrastId")
    private Long contrastId;

    /**
     * 用户绑定的手机号
     */
    @JsonProperty("Phone")
    private String phone;

    /**
     * 供应商类型
     */
    @JsonProperty("SupplierType")
    private SupplierTypeEnum supplierType;

    /**
     * 供应商会员Id
     */
    @JsonProperty("SupplierMemberId")
    private String supplierMemberId;

    /**
     * 是否新注册会员
     */
    @JsonProperty("IsNew")
    private Boolean isNew;

    /**
     * 是否自动注册
     */
    @JsonProperty("IsAuto")
    private Boolean isAuto;
}
