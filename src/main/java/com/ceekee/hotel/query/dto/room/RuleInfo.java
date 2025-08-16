package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 规则描述
 */
@Data
@NoArgsConstructor
public class RuleInfo {
    /**
     * 头部
     */
    private String head;

    /**
     * 说明
     */
    private String warnInfo;

    /**
     * 规则详情
     */
    private List<RuleInfoDetail> ruleInfoDetails;

    private boolean isSpecialRule;
}
