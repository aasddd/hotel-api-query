package com.ceekee.hotel.query.dto.room;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 优惠详情信息
 */
@Data
@NoArgsConstructor
public class DiscountDetailInfo {
    @JsonProperty("Id")
    private String id;
    @JsonProperty("Name")
    private String name;
    @JsonProperty("Amount")
    private BigDecimal amount;

}