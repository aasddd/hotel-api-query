package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 产品标签提示
 */
@Data
@NoArgsConstructor
public class ProductTagTips {
    private String title;
    private List<TipContent> content;
    private String maxSaveMoney;
}