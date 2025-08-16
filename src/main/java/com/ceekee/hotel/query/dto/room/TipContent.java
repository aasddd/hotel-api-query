package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 提示内容
 */
@Data
@NoArgsConstructor
public class TipContent {
    private String title;
    private TipContentContent content;
}