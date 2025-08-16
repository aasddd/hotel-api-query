package com.ceekee.hotel.query.dto;


import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CeeKee_Customer_Customer
 */
@Data
public class CustomerModel {

    private Long CKCCId;

    /**
     * 手机号
     */
    private String CKCCPhone;

    /**
     * 密码
     */
    private String CKCCPassword;

    /**
     * 头像
     */
    private String CKCCLogo;

    /**
     * 昵称
     */
    private String CKCCNickname;

    /**
     * 姓名
     */
    private String CKCCName;

    /**
     * 创建时间
     */
    private LocalDateTime CKCCCreateTime;

    /**
     * 创建IP
     */
    private String CKCCCreateIP;

    /**
     * 创建MAC地址
     */
    private String CKCCCreateMac;

    /**
     * 用户状态  0 待审核  1 有效(审核通过) 2 冻结 3 无效 4 审核驳回
     */
    private Integer CKCCState;

    /**
     * 我的奖励金额
     */
    private BigDecimal CKCCBonus;

    /**
     * 我的佣金金额
     */
    private BigDecimal CKCCCommission;

    /**
     * 我的总余额
     */
    private BigDecimal CKCCTotalAmount;

    /**
     * 推荐人ID
     */
    private Integer CKCCRecommen;

    /**
     * 登录类型  1 订房方  2酒店方
     */
    private Integer CKCCLoginType;

    private String CKCCLoginToKen;

    /**
     * QQ联合登录账号
     */
    private String CKCCQQLoginAccount;

    /**
     * 微信联合登录账号
     */
    private String CKCCWXLoginAccount;

    /**
     * 支付宝联合登录账号
     */
    private String CKCCZFBLoginAccount;

    /**
     * 0:代表伪登录，1:代表真实登录
     */
    private Integer CKCCLoginStatus;

    /**
     * 平台Id
     */
    private Integer CKCCPlatId;

    /**
     * 来源Id
     */
    private Integer CKCCRefId;

    /**
     * 活动id
     */
    private Integer CKCCActivityId;

    /**
     * 是否测试
     */
    private Integer CKCCIsTest;

    private String CKCCReferralCode;

    /**
     * 驳回原因
     */
    private String CKCCTurnDown;

    /**
     * 会员成长值
     */
    private Integer CKCCGrowthValue;

    /**
     * 最后一次登录时间
     */
    private LocalDateTime CKCCLastLoginTime;

    private Integer CKCCIsDel;

    /**
     * 修改时间
     */
    private LocalDateTime CKCCModifyTime;

    /**
     * VIP卡号
     */
    private String VipCardNo;

    /**
     * 是否VIP卡代理
     */
    private Integer IsVipCardAgent;

    /**
     * 1 大客户（直接金牌用户）
     */
    private Integer CustomerType;

    /**
     * 绑定合伙人时间
     */
    private LocalDateTime BindPartnerTime;

    /**
     * 绑定合伙人之前的推荐码
     */
    private String BeforeReferralCode;

    /**
     * 母账号Id
     */
    private Long ParentAccountId;

    /**
     * 是否主账号
     */
    private Integer IsMainAccount;

    /**
     * 备注
     */
    private String Remark;

    /**
     * 代理类型，0：无；1：景区折扣卡代理
     */
    private Integer AgentType;

    /**
     * 代理奖励 json {"PromoteRewardLevelOne":5,"PromoteRewardLevelTwo":1}
     */
    private String AgentReward;

    /**
     * 是否自动注册
     */
    private Boolean IsAutoRegister;

    /**
     * 是否拥有差旅菜单权限(是否是管理员)
     */
    private Boolean IsCLMeun;

    /**
     * 授信额度
     */
    private BigDecimal CreditQuota;

    /**
     * 企业Id
     */
    private Long EnterpriseId;

    private String ExternalId;

    /**
     * 12306登录账号
     */
    private String Train12306AccountNo;

    /**
     * 12306登录密码
     */
    private String Train12306AccountPwd;

    /**
     * 工号
     */
    private String WorkCode;

    /**
     * 邮箱
     */
    private String Email;

    /**
     * 华住会员ID
     */
    private String HzMemberId;

    /**
     * 是否下挂企业(华住优惠券相关逻辑)
     */
    private Integer IsJoinEnterprise;

    /**
     * 子企业Id
     */
    private Long ChildEnterpriseId;
}
