package com.ceekee.hotel.query.dto.policyquery;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 供应商会员信息
 *
 * 改写说明：
 * 1. 保持原有字段结构
 * 2. 添加便利方法便于业务判断
 * 3. 使用Builder模式便于对象创建
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierMemberModel {

    /**
     * 供应商会员id
     */
    private String supplierMemberId;

    /**
     * 供应商会员注册手机号
     */
    private String supplierMemberPhone;

    /**
     * 供应商会员等级
     */
    private String memberLevel;

    /**
     * 会员是否已经下挂到企业下
     * （企业跟华住签约，员工是华住会员后，是否又下挂到该企业（会员跟企业绑定关系））
     */
    @Builder.Default
    private Boolean isBindedToCompany = false;

    /**
     * 便利方法：检查是否有有效的会员ID
     * 改写说明：添加业务便利方法
     */
    public boolean hasValidMemberId() {
        return supplierMemberId != null && !supplierMemberId.trim().isEmpty();
    }

    /**
     * 便利方法：检查是否有有效的手机号
     */
    public boolean hasValidPhone() {
        return supplierMemberPhone != null &&
                !supplierMemberPhone.trim().isEmpty() &&
                supplierMemberPhone.matches("^1[3-9]\\d{9}$"); // 简单的手机号验证
    }

    /**
     * 便利方法：获取脱敏的手机号
     */
    public String getMaskedPhone() {
        if (!hasValidPhone()) {
            return "无手机号";
        }
        return supplierMemberPhone.substring(0, 3) + "****" +
                supplierMemberPhone.substring(7);
    }

    /**
     * 便利方法：检查是否为有效的供应商会员
     */
    public boolean isValidSupplierMember() {
        return hasValidMemberId() && hasValidPhone();
    }
}