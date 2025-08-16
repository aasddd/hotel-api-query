package com.ceekee.hotel.query.dto.register;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 错误模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorsModel {

    @JsonProperty("Type")
    private String type;

    @JsonProperty("ShortText")
    private String shortText;

    @JsonProperty("Code")
    private String code;

    @JsonProperty("Value")
    private String value;
}