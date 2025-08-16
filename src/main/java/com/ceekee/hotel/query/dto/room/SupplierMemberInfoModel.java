package com.ceekee.hotel.query.dto.room;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 供应商会员信息模型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierMemberInfoModel {

    /**
     * 供应商会员id
     */
    private String supplierMemberId;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 是否自动注册
     */
    private Boolean isAuto;

    public SupplierMemberInfoModel deepCopy() {
        return SupplierMemberInfoModel.builder()
                .supplierMemberId(this.supplierMemberId)
                .phone(this.phone)
                .isAuto(this.isAuto)
                .build();
    }
}