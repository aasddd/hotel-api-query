package com.ceekee.hotel.query.dto;


import lombok.Data;

/**
 * 搜索轨迹DTO
 */
@Data
public class SearchTrackDto {

    /**
     * 关键词
     */
    private String uniqueKey;

    /**
     * 关键词类型
     */
    private Integer uniqueKeyType;

    /**
     * 酒店位置
     */
    private Integer hotelPosition;

    /**
     * 是否推荐
     */
    private Boolean isRecommend;

    /**
     * 酒店距离
     */
    private Double hotelDistance;

    /**
     * 排序类型
     */
    private Integer rankType;

    /**
     * 列表页最小价
     */
    private Double minPrice;
}