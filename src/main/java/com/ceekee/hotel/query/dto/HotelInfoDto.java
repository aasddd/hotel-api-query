package com.ceekee.hotel.query.dto;

import com.ceekee.hotel.query.enums.BrandTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 酒店信息DTO
 */
@Data
@NoArgsConstructor
public class HotelInfoDto {

    /**
     * 是否协议酒店
     */
    private boolean isProtocol;

    /**
     * 是否华住酒店
     */
    private boolean isHuazhu;

    /**
     * 是否国际
     */
    private boolean isInternational;

    /**
     * 图片总数描述(5张)
     */
    private int imageAmount;

    /**
     * 行政区
     */
    private String district;

    /**
     * 行政区
     */
    private int districtCode;

    /**
     * 收藏数
     */
    private int collectCount;

    /**
     * 客人评分
     */
    private double reviewScore;

    /**
     * 五星级(原来Type)
     */
    private String starRateDesc = "";

    /**
     * 装修年份
     */
    private String renovationYear;

    /**
     * 相邻的十字路口描述(近浦东大道)
     */
    private String adjacentIntersection;

    /**
     * 周边交通
     */
    private String traffic;

    /**
     * 最长的酒店介绍
     */
    private String introDesc;

    /**
     * Logo源
     */
    private String logoSrc;

    /**
     * 开业时间
     */
    private LocalDateTime openDate;

    /**
     * 设施列表
     */
    private List<Long> facilityList = new ArrayList<>();

    /**
     * 品牌code
     */
    private int brandCode;

    /**
     * 品牌
     */
    private String brandName;

    /**
     * 集团
     */
    private String groupName;

    /**
     * 品牌属类
     */
    private Integer brandTypeEnum = BrandTypeEnum.OTHERS.getValue();

    /**
     * 自营协议价、发票信息
     */
    private String specialTips = "";

    /**
     * 特殊标签
     */
    private List<String> featureList = new ArrayList<>();

    /**
     * 酒店基本信息
     */
    private HotelSourceInfo hotelSource = new HotelSourceInfo();

    /**
     * es中的酒店优势率，用在贵就赔标志上，需要与列表取值一致
     */
    private int advantageRate;

    private boolean allTimeOnlyLocal;

    private boolean excludeCtripForAllTimeOnlyLocal;

    /**
     * 酒店业务管理操作类型(1:不参与业务)
     * 目前仅用于管理酒店是否参与造免费退
     */
    private int bizManagementOperation;
}
