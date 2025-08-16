package com.ceekee.hotel.query.dto.register;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 供应商会员注册
 */
@Data
public class RegisterResDto {

    /**
     * 是否成功
     */
    @JsonProperty("IsSuccess")
    private boolean isSuccess;

    /**
     * 供应商系统里的会员Id
     */
    @JsonProperty("SupplierMemberId")
    private String supplierMemberId;

    /**
     * 是否新注册
     */
    @JsonProperty("IsNew")
    private boolean isNew;

    /**
     * 注册失败原因
     */
    @JsonProperty("Error")
    private String error;
}
