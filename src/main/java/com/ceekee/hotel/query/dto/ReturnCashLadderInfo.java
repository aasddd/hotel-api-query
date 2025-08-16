package com.ceekee.hotel.query.dto;


import lombok.Data;
import java.math.BigDecimal;

/**
 * 返现阶梯信息
 */
@Data
public class ReturnCashLadderInfo {

    private Integer id;

    private Boolean isDefault;

    // 奖励额度(百分比)
    private BigDecimal rewardQuota;

    // 奖励对象类型：0入住人 1预订人
    private Integer rewardType;

    // 适用对象类型：0全员 1部分(不适用)
    private Integer practicalType;

    // 差标上限(百分比)
    private BigDecimal travelStandardMax;

    // 差标下限(百分比)
    private BigDecimal travelStandardMin;
}