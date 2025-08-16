package com.ceekee.hotel.query.dto.room;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 床型信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BedInfo {

    /**
     * 床型类型
     */
    private String bedType;

    /**
     * 床数量
     */
    private Integer bedCount;

    /**
     * 床尺寸
     */
    private String bedSize;
}