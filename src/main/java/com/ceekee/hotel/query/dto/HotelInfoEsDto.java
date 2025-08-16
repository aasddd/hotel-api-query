package com.ceekee.hotel.query.dto;


import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ES酒店信息DTO
 */
@Data
@Builder
public class HotelInfoEsDto {

    private long hotelId;

    /**
     * 酒店名称
     */
    private String hotelName;

    private String hotelGrade;

    /**
     * 酒店名称En
     */
    private String hotelNameEn;

    private String logo;

    /**
     * 城市信息
     */
    private CitysModel city;

    /**
     * 地区ID
     */
    private int areaCode;

    /**
     * 地区名称
     */
    private String areaName;

    /**
     * 邮政编码
     */
    private String postalCode;

    /**
     * 地址
     */
    private String address;

    /**
     * 靠近路段、位置
     */
    private String adjacentIntersection;

    /**
     * 商圈ID
     */
    private String businessDistrictCode;

    /**
     * 商圈名称
     */
    private String businessDistrictName;

    /**
     * 百度坐标系地理位置
     */
    private GeoModel geo;

    /**
     * 高德坐标系地理位置
     */
    private GeoModel aMapGeo;

    /**
     * 品牌ID
     */
    private int brandCode;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 集团名称
     */
    private String groupName;

    /**
     * 推荐星级
     */
    private int recommendLevel;

    /**
     * 用户评分
     */
    private double userRating;

    /**
     * 酒店电话
     */
    private String telephone;

    /**
     * 酒店传真号
     */
    private String fax;

    /**
     * 酒店星级
     */
    private int starRating;

    /**
     * 开业时间
     */
    private LocalDateTime openYear;

    /**
     * 装修时间
     */
    private LocalDateTime renovationYear;

    /**
     * 酒店房间数
     */
    private int roomQuantity;

    /**
     * 酒店介绍
     */
    private List<HotelDescription> descriptions = new ArrayList<>();

    /**
     * 重要备注
     */
    private String importantNotices;

    private String themes;

    private String policies;

    private String facilities;

    private boolean bookable;

    /**
     * 是否协议价
     */
    private boolean isInternational;

    /**
     * 客人总评
     */
    private double guestOverallRating;

    /**
     * 好评率
     */
    private double goodReviewRate;

    /**
     * 点评数
     */
    private int reviewCount;

    private List<HotelThemeEsDto> hotelTheme = new ArrayList<>();

    private List<HotelFacilityEsDto> hotelFacility = new ArrayList<>();

    private List<HotelPictureEsDto> hotelPicture = new ArrayList<>();

    private List<HotelPoiEsDto> hotelPoi = new ArrayList<>();

    /**
     * 供应商集合对象
     */
    private List<SupplierHotelMappingModel> supplierModelList = new ArrayList<>();

    /**
     * es中的酒店优势率
     */
    private int advantage_rate;

    /**
     * 酒店业务管理操作类型(1:不参与业务)
     * 目前仅用于管理酒店是否参与造免费退
     */
    private int bizManagementOperation;
}
