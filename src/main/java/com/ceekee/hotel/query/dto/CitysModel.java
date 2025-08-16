package com.ceekee.hotel.query.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 城市模型
 */
@Data
@Builder
public class CitysModel {

    private long id;

    /**
     * 名称
     */
    private String name;
}