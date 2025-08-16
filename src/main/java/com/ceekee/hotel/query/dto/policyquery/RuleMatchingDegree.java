package com.ceekee.hotel.query.dto.policyquery;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RuleMatchingDegree {

    /**
     * 规则id
     */
    private Long ruleId;

    /**
     * 规则符合度
     */
    private Integer matchCount;
}
