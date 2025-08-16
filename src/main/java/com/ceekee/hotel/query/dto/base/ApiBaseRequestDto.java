package com.ceekee.hotel.query.dto.base;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * API基础请求DTO
 * 改写说明：继承BaseRequest并添加具体的API请求字段
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
public class ApiBaseRequestDto<T extends BaseResponse> extends BaseRequest<ResponseWrapperDto<T>> {

    /**
     * 令牌
     */
    @JsonProperty("Token")
    private String token;

    /**
     * 会员Id
     */
    @JsonProperty("MemberId")
    private String memberId;

    /**
     * 版本号
     */
    @JsonProperty("Version")
    private String version;

    /**
     * 平台枚举
     * 改写说明：保留两个平台字段，可能有不同用途
     */
    @JsonProperty("PlatEnum")
    private Integer platEnum;

    /**
     * 平台id
     */
    @JsonProperty("PlatId")
    private Integer platId;

    /**
     * 渠道id
     */
    @JsonProperty("RefId")
    private Integer refId;

    /**
     * 客户端请求的IP
     */
    @JsonProperty("ClientIp")
    private String clientIp;

    /**
     * 跟踪ID
     * 改写说明：使用UUID.randomUUID()替代Guid.NewGuid()
     */
    @JsonProperty("TraceId")
    private String traceId;

    /**
     * 构造函数
     */
    public ApiBaseRequestDto() {
        this.traceId = UUID.randomUUID().toString().replace("-", "");
    }

    @Override
    public String getHttpMethod() {
        return "POST";
    }

    @Override
    public Map<String, String> getParameters() {
        return new HashMap<>();
    }

    @Override
    public void validate() {
        // 默认验证实现，子类可以重写
    }
}