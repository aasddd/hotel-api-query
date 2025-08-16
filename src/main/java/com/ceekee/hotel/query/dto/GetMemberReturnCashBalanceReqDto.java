package com.ceekee.hotel.query.dto;

import lombok.Data;

/**
 * 获取会员返现余额请求DTO
 */
@Data
public class GetMemberReturnCashBalanceReqDto {

    /**
     * 会员ID
     */
    private Long memberId;
}