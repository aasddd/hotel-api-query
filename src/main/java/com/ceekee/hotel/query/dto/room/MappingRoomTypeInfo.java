package com.ceekee.hotel.query.dto.room;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 合并房型信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MappingRoomTypeInfo {
    /**
     * 供应商酒店编码
     */
    private String supplierHotelCode;

    /**
     * 供应商房型编码
     */
    private String supplierRoomCode;

    /**
     * 供应商类型
     */
    private Integer supplierType;

    /**
     * 房型id
     */
    private String roomId;

    /**
     * 房型名称
     */
    private String name;

    /**
     * 房型图片
     */
    private String imageSrc;

    /**
     * 最大入住人数
     */
    private int liveNum;

    /**
     * 房型面积
     */
    private String roomArea;

    /**
     * 所在楼层
     */
    private String floor;

    /**
     * 是否有窗
     */
    private Integer hasWindowEnum;

    /**
     * 床型
     */
    private String bedType;

    /**
     * 床宽
     */
    private String bedWidth;
}
