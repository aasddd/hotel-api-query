package com.ceekee.hotel.query.dto.register;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RegisterResultInfoDto {

    @JsonProperty("UID")
    private String uid;

    @JsonProperty("Status")
    private String status;

}
