package com.ceekee.hotel.query.dto.policyquery;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 会员等级记录数
 * 改写说明：从内部类提取为独立类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberLevelRecords {

    /**
     * 会员等级
     */
    private Integer memberLevel;

    /**
     * 记录数
     */
    private Integer recordsCount;
}