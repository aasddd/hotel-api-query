package com.ceekee.hotel.query.dto.room;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 供应商映射信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MappingInfo {

    /**
     * 供应商房型code
     */
    private String supplierRoomCode;

    /**
     * 供应商类别
     */
    private Integer supplierType;
}