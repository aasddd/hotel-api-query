package com.ceekee.hotel.query.dto.register;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 扩展模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtensionModel {

    @JsonProperty("Id")
    private String id;

    @JsonProperty("Value")
    private String value;
}