package com.ceekee.hotel.query.dto.room;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 酒店特殊服务信息
 * 对应C#的HotelSpecialServiceInfo类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
public class HotelSpecialServiceInfo {

    /**
     * 单店特权Id
     */
    @JsonProperty("ServiceId")
    private String serviceId;

    /**
     * 单店特权名称
     */
    @JsonProperty("ServiceName")
    private String serviceName;

    /**
     * 单店特权开始时间
     */
    @JsonProperty("StartTime")
    private LocalDateTime startTime;

    /**
     * 单店特权结束时间
     */
    @JsonProperty("EndTime")
    private LocalDateTime endTime;

    /**
     * 使用规则
     */
    @JsonProperty("UseRules")
    private String useRules;

    /**
     * 每周禁用日 格式0101010，从周一开始，0：不禁用，1：禁用
     */
    @JsonProperty("WeekDisableDays")
    private String weekDisableDays;

    /**
     * 禁用日期列表
     */
    @JsonProperty("DisableDateList")
    private List<DisableDate> disableDateList;

    /**
     * 可以使用的卡号
     */
    @JsonProperty("ServiceBookerIdList")
    private List<String> serviceBookerIdList;
}