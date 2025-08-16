package com.ceekee.hotel.query.dto.policyquery;


import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 供应商会员信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierMember {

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
    @Builder.Default
    private Boolean isAuto = false;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 手机号提供方 0:自己，1:ceekee
     */
    @Builder.Default
    private Integer phoneProvider = 0;

    /**
     * 是否禁用（false-正常使用 true-禁用）
     * 改写说明：boolean类型，注释中的0/1改为false/true
     */
    @Builder.Default
    private Boolean isBlocked = false;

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

