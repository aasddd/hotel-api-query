package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 早餐规则枚举
 */
@Getter
public enum BreakfastEnum {
    /**
     * 不含早
     */
    NO_BREAKFAST(2, "不含早"),
    /**
     * 含早 - 单早
     */
    SINGLE_BREAKFAST(3, "含早"),
    /**
     * 含早 - 双早
     */
    DOUBLE_BREAKFAST(4, "含早"),
    /**
     * 含早 - 三早
     */
    THREE_BREAKFAST(5, "含早"),
    /**
     * 含早 - 四早
     */
    FOUR_BREAKFAST(6, "含早"),
    /**
     * 含早 - 五早
     */
    FIVE_BREAKFAST(7, "含早"),
    /**
     * 含早 - 六早
     */
    SIX_BREAKFAST(8, "含早"),
    /**
     * 含早 - 七早
     */
    SEVEN_BREAKFAST(9, "含早"),
    /**
     * 含早 - 八早
     */
    EIGHT_BREAKFAST(10, "含早"),
    /**
     * 含早 - 九早
     */
    NINE_BREAKFAST(11, "含早"),
    /**
     * 含早 - 十早
     */
    TEN_BREAKFAST(12, "含早");

    private final int value;
    private final String description;

    BreakfastEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static BreakfastEnum valueOf(int value) {
        for (BreakfastEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown BreakfastEnum value: " + value);
    }
}