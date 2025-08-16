package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 推荐规则信息
 */
@Data
@NoArgsConstructor
public class RecommendRuleInfos {
    /**
     * 策略图片
     */
    private String stragegyImgUrl;

    /**
     * 策略文案
     */
    private String strategyDesc;

    /**
     * 应用场景值
     */
    private String scenarioValue;

    /**
     * 应用场类型 recommend推荐，other其他
     */
    private String scenarioType;
}
