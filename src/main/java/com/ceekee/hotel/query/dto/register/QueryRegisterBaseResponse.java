package com.ceekee.hotel.query.dto.register;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 基础响应模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryRegisterBaseResponse {

    /**
     * 响应状态
     */
    @JsonProperty("ResponseStatus")
    private ResponseStatusModel responseStatus;

    @JsonProperty("ErrCode")
    private Integer errCode;

    @JsonProperty("ErrMsg")
    private String errMsg;

    @JsonProperty("Errors")
    private List<ErrorsModel> errors;

    @JsonProperty("TimeStamp")
    private LocalDateTime timeStamp;

    @JsonProperty("Version")
    private Double version;

    @JsonProperty("PrimaryLangID")
    private String primaryLangId;

    @JsonProperty("Warnings")
    private List<ErrorsModel> warnings;

    @JsonProperty("ApiUrl")
    private String apiUrl;

    @JsonProperty("SupplierOrderChannel")
    @Builder.Default
    private Integer supplierOrderChannel = 1;
}