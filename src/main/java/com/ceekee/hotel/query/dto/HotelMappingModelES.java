package com.ceekee.hotel.query.dto;


import lombok.Data;

/**
 * 酒店Mapping
 */
@Data
public class HotelMappingModelES {

    /**
     * 供应商酒店Id
     */
    private String supplierHotelCode;

    /**
     * 酒店供应商枚举
     */
    private Integer supplierType;

    /**
     * 供应商其他酒店id（住哪-艺龙id）
     */
    private String supplierOtherHotelId;

    /**
     * 托管企业
     */
    private Long trustEnterpriseId;
}