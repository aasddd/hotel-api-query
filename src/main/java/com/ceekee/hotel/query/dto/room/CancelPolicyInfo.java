package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 取消政策信息
 */
@Data
@NoArgsConstructor
public class CancelPolicyInfo {
    // 根据实际需要添加字段
    private String description;
    private BigDecimal penalty;
}
