package com.ceekee.hotel.query.dto.priceconfig;

import com.ceekee.hotel.query.dto.BaseRequestDto;
import lombok.Data;

@Data
public class GetEnterprisePriceConfigReqDto extends BaseRequestDto {

    private long enterpriseId;

    private Integer productType;

    private boolean isInternational;

    private String memberId;

}