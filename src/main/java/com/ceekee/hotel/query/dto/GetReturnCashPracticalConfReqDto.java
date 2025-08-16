package com.ceekee.hotel.query.dto;

import lombok.Data;
import java.util.List;

/**
 * 获取返现适用配置请求DTO
 */
@Data
public class GetReturnCashPracticalConfReqDto {

    /**
     * 企业id
     */
    private Long enterpriseId;

    private List<Long> memberIds;
}