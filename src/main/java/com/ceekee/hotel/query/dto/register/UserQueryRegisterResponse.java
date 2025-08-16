package com.ceekee.hotel.query.dto.register;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class UserQueryRegisterResponse extends QueryRegisterBaseResponse {

    @JsonProperty("ResultInfo")
    private RegisterResultInfoDto resultInfo;
}
