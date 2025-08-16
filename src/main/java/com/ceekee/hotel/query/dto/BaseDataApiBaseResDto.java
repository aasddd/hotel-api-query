package com.ceekee.hotel.query.dto;

import lombok.Data;

/**
 * 基础数据API响应DTO基类
 * @param <T> 数据类型
 */
@Data
public class BaseDataApiBaseResDto<T> {

    private String code;

    private String message;

    private T data;
}