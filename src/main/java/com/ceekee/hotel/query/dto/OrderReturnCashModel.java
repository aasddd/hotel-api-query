package com.ceekee.hotel.query.dto;


import lombok.Data;
import java.time.LocalDateTime;

/**
 *
 */
@Data
public class OrderReturnCashModel {

    /**
     * id
     */
    private Long COOId;

    /**
     * 订单号
     */
    private Long COOOrderSerialNo;

    /**
     * 会员号
     */
    private Long COODCustomerId;

    /**
     * 会员名
     */
    private String COOCustomerName;

    /**
     * 返现类型,1支付,2退款
     */
    private Integer COOType;

    /**
     * 返现状态,0待生效,1已生效
     */
    private Integer COOStatus;

    /**
     * 返现金额
     */
    private Integer COOReturnCashAmt;

    /**
     * 返现生效日期
     */
    private LocalDateTime COOValidDate;

    /**
     * 创建时间
     */
    private LocalDateTime COOCreateTime;

    /**
     * 修改时间
     */
    private LocalDateTime COOModifyTime;

    /**
     * 是否删除
     */
    private Integer COOIsDel;

    /**
     * 返现配置
     */
    private String COOReturnCashConf;
}