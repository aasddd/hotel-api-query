package com.ceekee.hotel.query.feign.model;


/**
 * API响应封装类
 * 对应C#中的ResponseWrapperDto
 *
 * @param <T> 响应数据类型
 */
public class ApiResponse<T> {

    /**
     * 响应code
     */
    private String code;

    /**
     * 响应信息（展示给用户的信息）
     */
    private String msg;

    /**
     * 响应信息（展示给用户的信息）
     */
    private String message;

    /**
     * 业务实体
     */
    private T data;

    /**
     * 请求唯一id(跟踪id)
     */
    private String traceId;

    /**
     * 真实的失败原因
     */
    private Object realErrorMsg;

    /**
     * 基础响应码
     */
    private String baseCode;

    /**
     * 基础响应消息
     */
    private String baseMsg;

    /**
     * 响应体
     */
    private String body;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public Object getRealErrorMsg() {
        return realErrorMsg;
    }

    public void setRealErrorMsg(Object realErrorMsg) {
        this.realErrorMsg = realErrorMsg;
    }

    public String getBaseCode() {
        return baseCode;
    }

    public void setBaseCode(String baseCode) {
        this.baseCode = baseCode;
    }

    public String getBaseMsg() {
        return baseMsg;
    }

    public void setBaseMsg(String baseMsg) {
        this.baseMsg = baseMsg;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}