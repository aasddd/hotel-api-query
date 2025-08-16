package com.ceekee.hotel.query.dto.room;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 供应商托管信息模型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierTrustInfoModel {

    /**
     * 是否已与集团签约
     */
    private Boolean isSigned;

    /**
     * 企业托管级别
     */
    private Integer membershipPrice;

    /**
     * 企业托管卡号
     */
    private String companyCardNo;

    /**
     * 会员手机号
     */
    private String phone;

    /**
     * 供应商会员id
     */
    private String supplierMemberId;

    /**
     * 供应商会员等级
     */
    private String supplierMemberLevel;

    /**
     * 扩展信息
     */
    private String extendedInfo;

    /**
     * 是否自己的托管卡(用于区分是否借卡)
     */
    private Boolean isSelf;

    /**
     * 会员是否已经下挂到企业下（企业跟华住签约，员工是华住会员后，是否又下挂到该企业（会员跟企业绑定关系））
     */
    private Boolean isBindedToCompany;

    /**
     * 折扣
     */
    private BigDecimal priceDiscount;

    /**
     * 供应商类型
     */
    private Integer supplierType;

    /**
     * 是否是定价
     */
    private Boolean isPricing;

    /**
     * 是否是SME借卡
     */
    private Boolean isSMEBorrow;

    public SupplierTrustInfoModel deepCopy() {
        return SupplierTrustInfoModel.builder()
                .isSigned(this.isSigned)
                .membershipPrice(this.membershipPrice)
                .companyCardNo(this.companyCardNo)
                .phone(this.phone)
                .supplierMemberId(this.supplierMemberId)
                .supplierMemberLevel(this.supplierMemberLevel)
                .extendedInfo(this.extendedInfo)
                .isSelf(this.isSelf)
                .isBindedToCompany(this.isBindedToCompany)
                .priceDiscount(this.priceDiscount != null ? new BigDecimal(this.priceDiscount.toString()) : null)
                .supplierType(this.supplierType)
                .isPricing(this.isPricing)
                .isSMEBorrow(this.isSMEBorrow)
                .build();
    }
}