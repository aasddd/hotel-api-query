package com.ceekee.hotel.query.dto.room;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 内部房型列表响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetInternalRoomListResDto {

    /**
     * 床型
     */
    private String bedType;

    /**
     * 床宽
     */
    private String bedWidth;

    /**
     * 所在楼层
     */
    private String floorPlace;

    /**
     * 是否有窗：1有窗，0无窗
     */
    private Integer hasWindow;

    /**
     * 房型图片
     */
    private String imageUrl;

    /**
     * 房型图片列表
     */
    private List<String> roomImageUrls;

    /**
     * 供应商mapping关系
     */
    private List<MappingInfo> mappingInfos;

    /**
     * 最大入住人数
     */
    private Integer maxPerson;

    /**
     * 房间面积
     */
    private String roomArea;

    /**
     * 思客房型id
     */
    private Long roomId;

    /**
     * 房型名称
     */
    private String roomName;

    /**
     * 来源的供应商
     */
    private Integer fromSupplier;

    /**
     * 设施id
     */
    private List<String> facilityIds;
}