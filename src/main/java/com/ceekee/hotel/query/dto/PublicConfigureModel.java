package com.ceekee.hotel.query.dto;

import lombok.Data;

/**
 * 公共字典配置
 */
@Data
public class PublicConfigureModel {

    /**
     * 父字典key
     */
    private String PKey;

    /**
     * 字典key
     */
    private String Key;

    /**
     * 字典value
     */
    private String Value;
}