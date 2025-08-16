package com.ceekee.hotel.query.dto;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 酒店源信息
 */
@Data
@NoArgsConstructor
public class HotelSourceInfo {

    private Long hotelId;

    private String hotelName;

    private String hotelGrade;

    private String hotelNameEn;

    private String telephone;

    private double recommendLevel;

    /**
     * 酒店介绍
     */
    private List<HotelDescription> descriptions;

    /**
     * 好评率
     */
    private double reviewGoodRate;

    /**
     * 点评数
     */
    private int reviewCount;

    /**
     * 值是五星级的5
     */
    private int starRate = 0;

    private GeoModel geo;

    /**
     * 高德坐标系
     */
    private GeoModel aMapGeo;

    private CitysModel city;

    private String address;

    private int starRating;

    /**
     * 商业区名称
     */
    private String businessDistrictName;

    private String coordinatesGoogle;

    private String coordinatesBaidu;

    private String businessDistrictCode;

    /**
     * 区域代码
     */
    private int areaCode;

    /**
     * 供应商集合对象
     */
    private List<SupplierHotelMappingModel> supplierModelList;

    private List<HotelPictureEsDto> hotelPicture = new ArrayList<>();

    /**
     * 特色标签
     */
    private String features;
}