package com.ceekee.hotel.query.dto;

import lombok.Data;

/**
 * 酒店描述信息
 */
@Data
public class HotelDescription {

    /**
     * 酒店描述类型代码：1-简短描述；2-长篇描述
     */
    private int category;

    /**
     * 酒店描述文本
     */
    private String text;
}