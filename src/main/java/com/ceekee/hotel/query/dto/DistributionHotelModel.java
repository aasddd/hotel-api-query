package com.ceekee.hotel.query.dto;


import lombok.Data;

import java.time.LocalDateTime;

/**
 * 分销酒店模型
 */
@Data
public class DistributionHotelModel {

    /**
     * 自增Id
     */
    private int DHId;

    /**
     * 分销酒店Id
     */
    private String DistributionHotelId;

    /**
     * 分销商匹配结果
     */
    private String DistributorMatchStatus;

    /**
     * 分销类型
     */
    private Integer DistributorType;

    /**
     * 分销酒店原始Id
     */
    private String DistributionOriginalHotelId;

    /**
     * 酒店Id
     */
    private Long HotelId;

    /**
     * 酒店名称
     */
    private String HotelName;

    /**
     * 是否国际酒店
     */
    private boolean IsInternational;

    /**
     * 是否分销
     */
    private boolean IsDisOnline;

    /**
     * 折扣类型 1.现金 2.比例
     */
    private Integer DiscountType;

    /**
     * 折扣值
     */
    private java.math.BigDecimal DiscountPrice;

    /**
     * 是否有效
     */
    private boolean IsValid;

    /**
     * 创建时间
     */
    private LocalDateTime CreateDate;

    /**
     *
     */
    private String Creator;

    /**
     * 更新时间
     */
    private LocalDateTime UpdateDate;

    /**
     *
     */
    private String UpdateName;

    /**
     *
     */
    private boolean IsPush;

    /**
     *
     */
    private String CityName;

    /**
     * 匹配度
     */
    private int MatchingDegree;

    /**
     * 灰度酒店
     */
    private int IsGreyHotel;

    /**
     * 合作商Id
     */
    private String PartnerId;

    /**
     * 分销的供应商
     */
    private String SupplierTypes;
}