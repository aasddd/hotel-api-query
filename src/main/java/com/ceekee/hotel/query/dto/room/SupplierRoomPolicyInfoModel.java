package com.ceekee.hotel.query.dto.room;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 供应商房型政策信息
 * 对应C#的SupplierRoomPolicyInfoModel类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
public class SupplierRoomPolicyInfoModel {

    /**
     * 供应商酒店ID
     */
    @JsonProperty("SupplierHotelCode")
    private String supplierHotelCode;

    /**
     * 房型id
     */
    @JsonProperty("RoomId")
    private String roomId;

    /**
     * 房型名称
     */
    @JsonProperty("RoomName")
    private String roomName;

    /**
     * 政策id
     */
    @JsonProperty("PolicyId")
    private String policyId;

    /**
     * 政策名称
     */
    @JsonProperty("PolicyName")
    private String policyName;

    /**
     * 库存
     */
    @JsonProperty("Inventory")
    private Integer inventory;

    /**
     * 价格类型
     * 0-普通分销价 1-普通会员价 2-托管价 3-客户真实会员价 4-美团洲际酒店价格 5-锦江战略价
     */
    @JsonProperty("PriceType")
    private Integer priceType;

    /**
     * 扩展信息
     */
    @JsonProperty("ExtInfo")
    private Object extInfo;
}