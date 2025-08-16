package com.ceekee.hotel.query.dto.room;

import lombok.*;

import java.util.List;

/**
 * 根据政策ID获取政策信息响应DTO
 * 继承自 RoomTypePolicyInfo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetRoomTypePolicyInfoResDto extends RoomTypePolicyInfo {

    /**
     * 供应商酒店ID
     */
    private String supplierHotelCode;

    /**
     * 供应商酒店ID
     */
    private String supplierOtherHotelId;

    /**
     * 房型名称
     */
    private String roomName;

    /**
     * 房间面积
     */
    private String roomArea;

    /**
     * 房型英文名称
     */
    private String roomNameEn;

    /**
     * 价格体系(携程)
     */
    private Integer rateCategory;

    /**
     * 携程，是否现转预
     */
    private Boolean canFGToPP;

    /**
     * 预计到店描述
     */
    @Builder.Default
    private String expectedStoreDesc = "房间整晚保留";

    /**
     * 当前政策缓存key
     */
    private String currentPolicyCacheKey;

    /**
     * 政策不可订时，屏蔽的缓存时间（单位：分钟）
     * 注：必须>=供应商政策缓存时间时间。否则会出现屏蔽结束后，又从供应商政策中取到该政策，而不是供应商最新的政策
     */
    private Integer shiedlingCacheTime;

    /**
     * 入住须知
     */
    private List<CheckInDesc> checkInDesList;

    /**
     * 景观
     */
    private List<String> viewName;

    /**
     * 床型信息
     */
    private List<BedGroup> bedGroups;

    /**
     * 是否机酒打包政策
     */
    @Builder.Default
    private Boolean isPackOfFlightPolicy = false;
}