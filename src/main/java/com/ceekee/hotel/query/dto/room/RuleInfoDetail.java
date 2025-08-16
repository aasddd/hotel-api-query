package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 规则详情
 */
@Data
@NoArgsConstructor
public class RuleInfoDetail {
    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private List<String> content;
}