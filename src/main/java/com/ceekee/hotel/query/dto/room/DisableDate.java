package com.ceekee.hotel.query.dto.room;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 禁用日期
 * 对应C#的DisableDate内部类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
public class DisableDate {

    /**
     * 禁用开始时间
     */
    @JsonProperty("StartTime")
    private LocalDateTime startTime;

    /**
     * 禁用结束时间
     */
    @JsonProperty("EndTime")
    private LocalDateTime endTime;
}