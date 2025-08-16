package com.ceekee.hotel.query.common;

import com.ceekee.hotel.query.enums.ResponseCodeEnum;
import com.ceekee.hotel.query.exceptions.DoException;

import java.util.List;

public final class RequestValidator {

    private static final ResponseCodeEnum ERR_CODE_PARAM_MISSING = ResponseCodeEnum.RESP_CODE_1001;
    private static final ResponseCodeEnum ERR_CODE_PARAM_INVALID = ResponseCodeEnum.RESP_CODE_1003;
    private static final String ERR_MSG_PARAM_MISSING = "client-error:Missing required arguments:%s";
    private static final String ERR_MSG_PARAM_INVALID = "client-error:Invalid arguments:%s";

    private RequestValidator() {
        // 私有构造函数，防止实例化
    }

    /**
     * 验证参数是否为空
     * @param name 参数名
     * @param value 参数值
     */
    public static void validateRequired(String name, Object value) {
        if (value == null) {
            throw new DoException(ERR_CODE_PARAM_MISSING, String.format(ERR_MSG_PARAM_MISSING, name));
        }
        if (value instanceof String && ((String) value).isEmpty()) {
            throw new DoException(ERR_CODE_PARAM_MISSING, String.format(ERR_MSG_PARAM_MISSING, name));
        }
    }

    /**
     * 验证字符串参数的最大长度
     * @param name 参数名
     * @param value 参数值
     * @param maxLength 最大长度
     */
    public static void validateMaxLength(String name, String value, int maxLength) {
        if (value != null && value.length() > maxLength) {
            throw new DoException(ERR_CODE_PARAM_INVALID, String.format(ERR_MSG_PARAM_INVALID, name));
        }
    }


    /**
     * 验证以逗号分隔的字符串参数的最大列表长度
     * @param name 参数名
     * @param value 参数值
     * @param maxSize 最大列表长度
     */
    public static void validateMaxListSize(String name, String value, int maxSize) {
        if (value == null) {
            return;
        }
        String[] array = value.split(",");
        if (array.length > maxSize) {
            throw new DoException(ERR_CODE_PARAM_INVALID, String.format(ERR_MSG_PARAM_INVALID, name));
        }
    }

    /**
     * 验证布尔列表参数的最大列表长度
     * @param name 参数名
     * @param value 参数值
     * @param maxSize 最大列表长度
     */
    public static void validateMaxListSize(String name, List<Boolean> value, int maxSize) {
        if (value != null && value.size() > maxSize) {
            throw new DoException(ERR_CODE_PARAM_INVALID, String.format(ERR_MSG_PARAM_INVALID, name));
        }
    }



    /**
     * 验证字符串参数的最小长度
     * @param name 参数名
     * @param value 参数值
     * @param minLength 最小长度
     */
    public static void validateMinLength(String name, String value, int minLength) {
        if (value != null && value.length() < minLength) {
            throw new DoException(ERR_CODE_PARAM_INVALID, String.format(ERR_MSG_PARAM_INVALID, name));
        }
    }

    /**
     * 验证数字参数的最大值
     * @param name 参数名
     * @param value 参数值
     * @param maxValue 最大值
     */
    public static void validateMaxValue(String name, Long value, long maxValue) {
        if (value != null && value > maxValue) {
            throw new DoException(ERR_CODE_PARAM_INVALID, String.format(ERR_MSG_PARAM_INVALID, name));
        }
    }

    /**
     * 验证数字参数的最小值
     * @param name 参数名
     * @param value 参数值
     * @param minValue 最小值
     */
    public static void validateMinValue(String name, Long value, long minValue) {
        if (value != null && value < minValue) {
            throw new DoException(ERR_CODE_PARAM_INVALID, String.format(ERR_MSG_PARAM_INVALID, name));
        }
    }

    /**
     * 验证int类型数字参数的最小值
     * @param name 参数名
     * @param value 参数值
     * @param minValue 最小值
     */
    public static void validateMinValue(String name, int value, int minValue) {
        if (value < minValue) {
            throw new DoException(ERR_CODE_PARAM_INVALID, String.format(ERR_MSG_PARAM_INVALID, name));
        }
    }

    /**
     * 验证long类型数字参数的最小值
     * @param name 参数名
     * @param value 参数值
     * @param minValue 最小值
     */
    public static void validateMinValue(String name, long value, long minValue) {
        if (value < minValue) {
            throw new DoException(ERR_CODE_PARAM_INVALID, String.format(ERR_MSG_PARAM_INVALID, name));
        }
    }
}