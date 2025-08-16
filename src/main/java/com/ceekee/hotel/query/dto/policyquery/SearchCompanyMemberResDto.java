package com.ceekee.hotel.query.dto.policyquery;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 华住会员企业等级查询响应体
 *
 * 改写说明：
 * 1. 使用BigDecimal替代decimal提高精度
 * 2. 使用@Builder.Default设置默认值
 * 3. 添加了便利方法便于业务判断
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchCompanyMemberResDto {

    /**
     * 是否TMC
     */
    @Builder.Default
    private Boolean isTMC = true;

    /**
     * 企业会员价枚举
     */
    private Integer membershipPrice;

    /**
     * 对应思客托管卡号
     */
    private String tmcCardNo;

    /**
     * 对应思客中介验证码
     */
    private String tmcAuthCode;

    /**
     * 企业卡号
     */
    private String cardNo;

    /**
     * 会员等级对应折扣价格
     * 改写说明：使用BigDecimal替代decimal
     */
    private BigDecimal priceDiscount;

    /**
     * 企业支付方式
     */
    private Integer debitType;

    /**
     * 是否已与华住签约
     */
    @Builder.Default
    private Boolean isSigned = false;

    /**
     * 供应商类型
     */
    private Integer supplierType;

    /**
     * 扩展信息
     */
    private String extendedInfo;

    /**
     * 供应商会员信息
     */
    private SupplierMemberModel supplierMember;

    /**
     * 是否自己的托管卡
     */
    @Builder.Default
    private Boolean isSelf = false;

    /**
     * 是否是定价
     */
    @Builder.Default
    private Boolean isPricing = false;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否SME借卡
     */
    @Builder.Default
    private Boolean isSMEBorrow = false;

    /**
     * 便利方法：检查是否有有效的托管卡
     * 改写说明：添加业务便利方法
     */
    public boolean hasValidTrustCard() {
        return isSigned != null && isSigned &&
                tmcCardNo != null && !tmcCardNo.trim().isEmpty();
    }

    /**
     * 便利方法：检查是否有价格折扣
     */
    public boolean hasPriceDiscount() {
        return priceDiscount != null && priceDiscount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * 便利方法：获取格式化的折扣信息
     */
    public String getFormattedDiscount() {
        if (priceDiscount == null) {
            return "无折扣";
        }
        return String.format("%.2f", priceDiscount.multiply(new BigDecimal("100"))) + "%";
    }

    /**
     * 便利方法：检查是否为有效的企业会员
     */
    public boolean isValidCompanyMember() {
        return isTMC != null && isTMC &&
                isSigned != null && isSigned &&
                supplierType != null;
    }
}