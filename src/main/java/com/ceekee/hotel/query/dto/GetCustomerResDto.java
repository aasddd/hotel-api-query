package com.ceekee.hotel.query.dto;

import lombok.Data;

/**
 * 客户信息响应DTO
 */
@Data
public class GetCustomerResDto extends CustomerModel {
    /**
     * 客户企业所属战略渠道ID
     */
    public Integer AgentPlatId;
}