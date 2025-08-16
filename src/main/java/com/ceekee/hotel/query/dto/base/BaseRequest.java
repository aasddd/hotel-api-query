package com.ceekee.hotel.query.dto.base;


import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 基础请求类，存放一些通用的请求参数
 * 改写说明：实现IRequest接口，提供通用的请求功能
 */
@Data
public abstract class BaseRequest<T extends BaseResponse> implements IRequest<T> {

    /**
     * HTTP请求头参数
     * 改写说明：使用HashMap替代DoDictionary
     */
    private Map<String, String> headerParams;

    /**
     * 请求目标AppKey
     */
    private String targetAppKey;

    @Override
    public void addHeaderParameter(String key, String value) {
        getHeaderParameters().put(key, value);
    }

    @Override
    public Map<String, String> getHeaderParameters() {
        if (this.headerParams == null) {
            this.headerParams = new HashMap<>();
        }
        return this.headerParams;
    }

    @Override
    public String getTargetAppKey() {
        return this.targetAppKey;
    }

    @Override
    public void setTargetAppKey(String targetAppKey) {
        this.targetAppKey = targetAppKey;
    }

    /**
     * 获取协议级参数
     * 改写说明：默认实现返回空HashMap
     */
    @Override
    public Map<String, String> getParameters() {
        return new HashMap<>();
    }

    /**
     * 子类必须实现的验证方法
     */
    @Override
    public abstract void validate();

    /**
     * 子类必须实现的HTTP方法
     */
    @Override
    public abstract String getHttpMethod();
}
