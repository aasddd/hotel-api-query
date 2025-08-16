package com.ceekee.hotel.query.dto;

import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 获取房型列表响应DTO
 */
@Data
public class GetRoomListResDto {

    /**
     * 酒店ID
     */
    private Long hotelId;

    /**
     * 酒店名称
     */
    private String hotelName;

    private String hotelGrade;

    /**
     * 解密后的会员id
     */
    private Long decryptedMemberId;

    /**
     * 房型列表
     */
    private List<RoomTypeInfoDto> rooms;

    /**
     * 现付酒店：酒店前台付款，取发票自行报销
     */
    private String titleDesc;

    /**
     * 开始日期
     */
    private LocalDateTime startDate;

    /**
     * 开始日期
     */
    private LocalDateTime endDate;

    /**
     * 最小价
     */
    private Integer minimumPrice;

    /**
     * 红包金额
     */
    private Integer couponAmount;

    /**
     * 团房房型信息
     */
    private GroupRoomModel groupRoomInfo;

    /**
     * 该酒店是否被企业过滤
     */
    private Boolean isFilterHotel;

    /**
     * 房型政策筛选条件
     */
    private List<FilterInfo> filterRoomPolicies;

    /**
     * 特殊政策展示配置
     */
    private Boolean notModify;

    /**
     * 是否是劣势酒店
     */
    private Boolean isInferiorHotel = false;

    /**
     * 团房信息类
     */
    @Data
    public static class GroupRoomModel {
        /**
         * 名称
         */
        private String name = "多间优惠长住优惠";

        /**
         * 起订房间数
         */
        private Integer minimumRoomCount = 5;

        /**
         * 散房原始价格
         */
        private Integer orginalSalePrice;

        /**
         * 预估最小价格
         */
        private Integer imputedMinSalePrice;

        /**
         * 预估最小价格
         */
        private Integer imputedMaxSalePrice;

        /**
         * 价格描述
         */
        private String priceDesc = "平均散客价：6~8折";
    }

    /**
     * 筛选条件
     */
    @Data
    public static class FilterInfo {
        /**
         * 类型
         */
        private Integer type;

        /**
         * 值
         */
        private String code;

        /**
         * 名称
         */
        private String name;

        /**
         * 是否选中
         */
        private Boolean isSelect = false;
    }
}