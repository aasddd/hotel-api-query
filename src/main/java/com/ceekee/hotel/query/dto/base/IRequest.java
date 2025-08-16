package com.ceekee.hotel.query.dto.base;

import java.util.Map;

/**
 * 请求接口
 * 改写说明：简化泛型约束，Java中没有where T : BaseResponse的约束语法
 */
public interface IRequest<T extends BaseResponse> {

    /**
     * 添加请求头参数
     */
    void addHeaderParameter(String key, String value);

    /**
     * 获取请求头参数
     */
    Map<String, String> getHeaderParameters();

    /**
     * 获取目标AppKey
     */
    String getTargetAppKey();

    /**
     * 设置目标AppKey
     */
    void setTargetAppKey(String targetAppKey);

    /**
     * 验证请求参数
     */
    void validate();

    /**
     * 获取协议级参数
     */
    Map<String, String> getParameters();

    /**
     * 获取HTTP方法
     */
    String getHttpMethod();
}