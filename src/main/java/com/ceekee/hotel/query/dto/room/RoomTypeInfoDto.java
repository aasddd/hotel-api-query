package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 房型信息
 */
@Data
@NoArgsConstructor
public class RoomTypeInfoDto {

    private Long hotelId;

    /**
     * 供应商酒店code
     */
    private String supplierHotelCode;

    /**
     * 房型ID
     */
    private String id;

    /**
     * 房型名称
     */
    private String name;

    /**
     * 原始房型名称(内部使用，不对外输出)
     */
    private String orgName;

    /**
     * 房型英文名称
     */
    private String nameEn = "";

    /**
     * 房型图片
     */
    private String imageSrc;

    /**
     * 房型图片列表
     */
    private List<String> roomImageUrls;

    /**
     * 床型+面积 如：大床   23㎡
     */
    private String bedAndAreaDesc;

    /**
     * 是否有窗
     */
    private Integer hasWindowEnum;

    /**
     * 有窗  1-4层   可住2人
     */
    private String windowAndFloorPeoplesDesc;

    /**
     * 楼层
     */
    private String floor;

    /**
     * 房间面积
     */
    private String roomArea;

    /**
     * 可容纳人数，最大入住人数
     */
    private Integer liveNum;

    /**
     * 床宽
     */
    private String bedWidth;

    /**
     * 床型
     */
    private String bedType;

    /**
     * 床型类别
     * 用于前端进行大床 双床房分tab签
     */
    private int bedCategory;

    /**
     * 政策列表
     */
    private List<RoomTypePolicyInfo> policyInfos = new ArrayList<>();

    /**
     * 排序和按价格配置加价格使用
     */
    private int salesPrice;

    /**
     * 最低价对应的政策id
     */
    private String policyId;

    /**
     * 积分抵扣消耗数量
     */
    private int bonusPointsUseAmount;

    /**
     * 房型来源
     */
    private Integer fromSupplier;

    /**
     * 是否国际
     */
    private boolean isInternational;

    /**
     * 是否显示特殊价格
     */
    private int isShowSpecialPrice;

    /**
     * 试用账号资源优惠金额
     */
    private int discountsPrice;

    /**
     * 合并的房型数据(内部使用，不对外输出)
     */
    private List<MappingRoomTypeInfo> mappingRoomTypes;

    /**
     * 思客房型Id
     */
    private Long ckRoomId;

    /**
     * 该房型是否被企业过滤
     */
    private boolean isFilterRoom;

    /**
     * 标准卖价(排除个人会员价和托管价)
     */
    private int standardSalesPrice;

    /**
     * 设施id
     */
    private List<String> facilityIds;

    /**
     * 是否收托管服务费
     */
    private boolean isTrust;

    /**
     * 门市价，根据集团的折扣计算而来
     */
    private int marketPrice;

    /**
     * 有协议价的折扣
     */
    private BigDecimal discount;

    /**
     * 展示政策数量
     */
    private int showPolicyCount = 3;

    /**
     * 是否存在azgo房型MP
     */
    private boolean hasAzgoRoomMapping;
}


