package com.ceekee.hotel.query.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 失败记录值
 * 对应C#的FailRecordValue内部类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
public class FailRecordValue {

    @JsonProperty("Count")
    private Integer count;

    @JsonProperty("ExpireTime")
    private LocalDateTime expireTime;
}