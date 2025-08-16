package com.ceekee.hotel.query.dto.hotel;

import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 供应商酒店信息
 */
@Data
@AllArgsConstructor
public class SupplierHotelInfoModel {

    /**
     * 供应商类别
     */
    private Integer supplierType;

    /**
     * 供应商酒店编码
     */
    private String supplierHotelCode;

}
