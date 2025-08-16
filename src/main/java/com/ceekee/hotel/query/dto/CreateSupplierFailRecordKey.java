package com.ceekee.hotel.query.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 创建供应商失败记录Key
 * 对应C#的CreateSupplierFailRecordKey类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
public class CreateSupplierFailRecordKey {

    @JsonProperty("HotelId")
    private Long hotelId;

    @JsonProperty("SupplierType")
    private Integer supplierType;

    @JsonProperty("SupplierHotelCode")
    private String supplierHotelCode;

    @JsonProperty("SupplierRoomCode")
    private String supplierRoomCode;

    @JsonProperty("SupplierPolicyCode")
    private String supplierPolicyCode;

    @JsonProperty("FailedDate")
    private LocalDate failedDate;

    /**
     * 生成字段Key
     * 对应C#的ToFieldKey方法
     * 格式：supplierType:supplierHotelCode:supplierRoomCode:supplierPolicyCode
     */
    public String toFieldKey() {
        return String.format("%d:%s:%s:%s",
                supplierType,
                supplierHotelCode,
                supplierRoomCode,
                supplierPolicyCode);
    }

    /**
     * 生成Hash Key
     * 对应C#的ToHashKey方法
     * 格式：createSupplierOrderFail:Block:yyyyMMdd:hotelId
     */
    public String toHashKey() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        return String.format("createSupplierOrderFail:Block:%s:%d",
                failedDate.format(formatter),
                hotelId);
    }


}