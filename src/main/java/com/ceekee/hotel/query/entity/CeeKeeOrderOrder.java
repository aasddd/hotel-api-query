package com.ceekee.hotel.query.entity;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 思客订单实体类
 * 对应表：CeeKee_Order_Order
 */
@Data
@NoArgsConstructor
public class CeeKeeOrderOrder {

    /**
     * 主键ID
     */
    private Long cooId;

    /**
     * 订单号
     */
    private Long cooSerialNo;

    /**
     * 订单状态
     */
    private Integer cooStatus;

    /**
     * 选中酒店Id
     */
    private Long cooHotelId;

    /**
     * 选中酒店名称
     */
    private String cooHotelName;

    /**
     * 需求人Id
     */
    private Long cooDCustomerId;

    /**
     * 总价格
     */
    private Integer cooAllTotalPrice;

    /**
     * 总结算
     */
    private Integer cooAllTotalCost;

    /**
     * 待支付价格
     */
    private Integer cooPayPrice;

    /**
     * 价格列表
     */
    private String cooPriceList;

    /**
     * 入住时间列表
     */
    private String cooCheckList;

    /**
     * 支付类型，1预付，2现付
     */
    private Integer cooPaymentType;

    /**
     * 早餐类型
     */
    private Integer cooBreakfastrType;

    /**
     * 取消政策
     */
    private Integer cooPrepayType;

    /**
     * 过期时间
     */
    private LocalDateTime cooExpireTime;

    /**
     * 创建时间
     */
    private LocalDateTime cooCreateTime;

    /**
     * 修改时间
     */
    private LocalDateTime cooModifyTime;

    /**
     * 订单类型   1 自选  2 智选  3 艺龙散客单
     */
    private Integer cooOrderType;

    /**
     * 价格历史
     */
    private String cooPriceListHistory;

    /**
     * 平台Id
     */
    private Integer cooPlatId;

    /**
     * 渠道ID
     */
    private Integer cooRefId;

    /**
     * 订单活动ID
     */
    private Integer cooActivityId;

    /**
     * 是否测试订单
     */
    private Integer cooIsTest;

    /**
     * 需求单是否已处理
     */
    private Integer cooIsProcess;

    /**
     * 是否删除 0.否 1.是
     */
    private Integer cooIsDel;

    /**
     * 是否联系过客人
     */
    private Integer cooIsContacted;

    /**
     * 供应商总价
     */
    private BigDecimal supplierTotalPrice;

    /**
     * 是否合伙人订单
     */
    private Boolean isPartnerOrder;

    /**
     * 是否合伙人首单
     */
    private Boolean isPartnerFirstOrder;

    /**
     * 是否是差旅订单
     */
    private Integer isTravelBusinessOrder;

    /**
     * 供应商订单号
     */
    private String supplierOrderSerialNo;

    /**
     * 是否协议酒店订单
     */
    private Boolean isProtocolOrder;

    /**
     * 是否TMC订单
     */
    private Boolean isTmcOrder;

    /**
     * 企业ID
     */
    private Long enterpriseId;

    /**
     * 是否自费
     */
    private Boolean isSelfPaid;

    /**
     * 创建时超标金额
     */
    private BigDecimal createExceedPrice;

    /**
     * 支付方式
     */
    private Integer payType;

    /**
     * 1:艺龙订单 , 2:携程订单
     */
    private Integer supplierType;

    /**
     * 0:第三方未确认,1:第三方已确认
     */
    private Integer supplierConfirm;

    /**
     * 酒店资源类型 0.老 1.新
     */
    private Boolean resourceType;

    /**
     * 部门Id
     */
    private Long departmentId;

    /**
     * 部门级别
     */
    private Integer departmentLevel;

    /**
     * 部门层级
     */
    private String departmentPath;

    /**
     * 0-线上;1-线下;
     */
    private Integer isRecord;

    /**
     * 下单版本号
     */
    private String version;

    /**
     * 信用卡表id
     */
    private Long creditId;

    /**
     * 取消原因ID
     */
    private Integer cancelReasonId;

    /**
     * 取消原因
     */
    private String cancelReasonStr;

    /**
     * 最晚取消时间
     */
    private LocalDateTime lastCancelTime;

    /**
     * 取消扣款金额
     */
    private Integer cancelAmount;

    /**
     * 信用卡是否冻结成功
     */
    private Boolean isCreditFreeze;

    /**
     * 上一次执行同步状态的时间
     */
    private LocalDateTime cooLastSynchStateTime;

    /**
     * 是否国际
     */
    private Boolean isInternational;

    /**
     * 酒店英文名称
     */
    private String cooHotelNameEn;

    /**
     * 取消罚款列表
     */
    private String cancelAmountList;

    /**
     * 确认号
     */
    private String confirmNo;

    /**
     * 是否拦截订单
     */
    private Boolean isInterceptOrder;

    /**
     * 是否等待确认
     */
    private Boolean isWaitConfirm;

    /**
     * BeLink供应商Id
     */
    private String beLinkSupplierId;

    /**
     * 创建人名字
     */
    private String creatorName;

    /**
     * 外采
     */
    private Boolean isPurchase;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 真实订单类型
     */
    private Integer realOrderType;

    /**
     * OTA价格
     */
    private BigDecimal otaTotalPrice;

    /**
     * 价格来源（供应商）
     */
    private Integer priceFrom;

    /**
     * 下单时保存的原始总额（金额始终不会被改）
     */
    private BigDecimal cooOrignalTotalPrice;

    /**
     * 是否客户承担
     */
    private Boolean isCustomerPaid;

    /**
     * 使用积分数
     */
    private BigDecimal bonusPointsUseAmount;

    /**
     * 积分抵扣金额
     */
    private BigDecimal bonusPointsPayAmount;

    /**
     * 城市名称
     */
    private String cityName;

    /**
     * 整个酒店最低房最低政策价格
     */
    private BigDecimal minTotalPrice;

    /**
     * 客户端ip
     */
    private String customerIp;

    /**
     * 房费
     */
    private BigDecimal roomFee;

    /**
     * 税费
     */
    private BigDecimal taxFee;

    /**
     * 费用明细
     */
    private String feeDetail;

    /**
     * 代理平台ID
     */
    private String agentPlatId;

    /**
     * 代理订单归属
     */
    private Integer agentOrderOwnership;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 重试订单,0则不需要重试订单，否则是重试订单，数字代表重试次数
     */
    private Integer retryOrder;

    /**
     * 嵌套H5模式用户的请求跟踪id
     */
    private String reqTraceId;

    /**
     * 取消号
     */
    private String cancellationNo;

    /**
     * 代理商总结算价
     */
    private Integer cooAgentAllTotalCost;
}
