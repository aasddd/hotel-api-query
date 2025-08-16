package com.ceekee.hotel.query.dto.register;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 响应错误模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseErrorModel {

    @JsonProperty("Message")
    private String message;

    @JsonProperty("SeverityCode")
    private String severityCode;

    @JsonProperty("ErrorFields")
    private Object[] errorFields;

    @JsonProperty("ErrorClassification")
    private String errorClassification;
}