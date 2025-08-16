package com.ceekee.hotel.query.dto.register;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 响应状态模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseStatusModel {

    @JsonProperty("Ack")
    private String ack;

    @JsonProperty("Errors")
    private List<ResponseErrorModel> errors;

    @JsonProperty("Extension")
    private List<ExtensionModel> extension;
}
