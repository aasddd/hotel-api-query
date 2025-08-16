package com.ceekee.hotel.query.dto;


import lombok.Data;

/**
 * 思客业务代表类
 */
@Data
public class BusinessRepresentativeResDto {

    /**
     * 对应[CeeKee_Sys_Admin].[dbo].[CeeKee_Admin_UserInfo]的[AUId]
     */
    private Long id;

    /**
     * 姓名
     */
    private String name;

    /**
     * 姓名（英文）
     */
    private String enName;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 电话国家码 中国：86
     */
    private Integer mobileCountryCode = 86;

    /**
     * 手机号码
     */
    private String mobileNumber;
}