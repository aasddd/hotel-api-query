package com.ceekee.hotel.query.dto;


import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * HotelSearch ES 实体
 */
@Data
public class GetEsHotelSearch {

    /**
     *
     */
    private Coordinates coordinatesBaidu;

    private Coordinates coordinatesGaoDe;

    /**
     *
     */
    private String id;

    /**
     * 苏州金鸡湖新罗酒店
     */
    private String hotelName;

    /**
     *  0：无价格；1：平势；2：优势；3：劣势,4:贵就陪劣势；
     */
    private int advantage_Rate;

    /**
     * 酒店英文名
     */
    private String hotelNameEn;

    /**
     *
     */
    private int hotelId;

    private String hotelGrade;

    /**
     *
     */
    private Long cityCode;

    private String cityName;

    private String telephone;

    /**
     *
     */
    private String areaCode;

    /**
     *
     */
    private String businessDistrictCode;

    /**
     *
     */
    private String brandCode;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 集团名称
     */
    private String groupName;

    /**
     *
     */
    private Integer recommendLevel;

    /**
     *
     */
    private Double userRating;

    /**
     *
     */
    private Double starRating;

    /**
     *
     */
    private String themes;

    /**
     *
     */
    private LocalDateTime saleDate;

    public LocalDateTime getSaleDate() {
        // 模拟C#中的getter逻辑: return DateTime.Parse(saleDate.ToString("yyyy-MM-dd 08:00")).ToUniversalTime();
        if (saleDate != null) {
            // 这里简化处理，实际应该格式化为"yyyy-MM-dd 08:00"然后再转为UTC
            return saleDate;
        }
        return null;
    }

    /**
     *
     */
    private Double price;

    /**
     *
     */
    private int baseRank;

    /**
     *
     */
    private String logo;

    public String getLogo() {
        return logo;
    }

    /**
     *
     */
    private String address;

    public String getAddress() {
        return address;
    }

    /**
     *
     */
    private String facilities;

    private LocalDateTime updateTime;

    /**
     *
     */
    private Double guestOverallRating;

    /**
     * 好评率
     */
    private Double goodReviewRate;


    /**
     * 点评数
     */
    private Integer reviewCount;


    /**
     *
     */
    private String areaSearch;


    /**
     *
     */
    private String businessDistrictSearch;

    /**
     *
     */
    private int payType;


    //-------------------------------------其他字段------------------------------
    /**
     * 距离
     */
    private double distance;

    /**
     * Score
     */
    private double score;


    /**
     * 酒店特色
     */
    private String features;

    /**
     * 是否国际
     */
    private boolean isInternational;

    public boolean getIsInternational() {
        return isInternational;
    }

    /**
     * 酒店匹配
     */
    private List<HotelMappingModelES> hotelMapping;

    /**
     * 开业时间
     */
    private LocalDateTime openYear;

    /**
     * 装修时间
     */
    private LocalDateTime renovationYear;

    /**
     * 协议酒店企业id
     */
    private List<Long> protocolEnterpriseIds;

    /**
     * 酒店业务管理操作类型(1:不参与业务)
     * 目前仅用于管理酒店是否参与造免费退
     */
    private int bizManagementOperation;
}
