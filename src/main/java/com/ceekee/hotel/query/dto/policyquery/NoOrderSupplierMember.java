package com.ceekee.hotel.query.dto.policyquery;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 无订单供应商会员信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoOrderSupplierMember {

    /**
     * 供应商类型
     */
    private Integer supplierType;

    /**
     * 供应商会员Id
     */
    private String supplierMemberId;

    /**
     * 是否自动注册
     */
    private Boolean isAuto;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 手机号提供 0:自己，1:ceekee
     */
    private Integer phoneProvider;

    /**
     * 是否禁用（0-正常使用 1-禁用）
     */
    private Boolean isBlocked;

    /**
     * 只查政策(不查价格)
     */
    @Builder.Default
    private Boolean onlyPolicy = false;

    /**
     * 是否是推送分销商价格时的查价
     */
    @Builder.Default
    private Boolean distributionPush = false;
}
