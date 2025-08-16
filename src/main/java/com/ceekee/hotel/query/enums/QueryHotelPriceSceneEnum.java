package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 查价场景枚举
 */
@Getter
public enum QueryHotelPriceSceneEnum {
    /**
     * 默认
     */
    Default(0, "默认"),

    /**
     * 内部系统查价
     */
    InnerFetch(1, "内部系统查价"),

    /**
     * 预加载
     */
    Preload(2, "预加载"),

    /**
     * 订单查价
     */
    OrderFetch(3, "订单查价");

    private final Integer code;
    private final String description;

    QueryHotelPriceSceneEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

}