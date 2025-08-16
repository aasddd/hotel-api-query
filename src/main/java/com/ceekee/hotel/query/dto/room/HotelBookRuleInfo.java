package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 酒店预订规则信息
 */
@Data
@NoArgsConstructor
public class HotelBookRuleInfo {
    // 根据实际需要添加字段
    private String rule;
    private String description;
}