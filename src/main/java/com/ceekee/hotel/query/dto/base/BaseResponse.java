package com.ceekee.hotel.query.dto.base;

import com.ceekee.hotel.query.enums.ResponseCodeEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 基础响应类
 * 改写说明：移除XML注解，使用Jackson JSON注解
 */
@Data
@AllArgsConstructor
public abstract class BaseResponse {

    /**
     * 响应码
     */
    @JsonProperty("BaseCode")
    private String baseCode;

    /**
     * 响应信息
     */
    @JsonProperty("BaseMsg")
    private String baseMsg;

    /**
     * 响应URL
     */
    @JsonProperty("BaseUrl")
    private String baseUrl;

    /**
     * 响应原始内容
     */
    private String body;

    /**
     * 构造函数
     * 改写说明：设置默认的成功状态
     */
    public BaseResponse() {
        this.baseCode = ResponseCodeEnum.RESP_CODE_0000.getCode();
        this.baseMsg = "成功";
    }

    /**
     * 响应结果是否成功
     * 改写说明：使用方法而不是属性
     */
    public boolean isSuccess() {
        return this.baseCode == ResponseCodeEnum.RESP_CODE_0000.getCode();
    }
}