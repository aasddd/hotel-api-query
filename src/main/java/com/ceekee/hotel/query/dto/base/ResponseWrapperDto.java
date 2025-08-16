package com.ceekee.hotel.query.dto.base;


import com.ceekee.hotel.query.enums.ResponseCodeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * 响应包装DTO
 * 改写说明：泛型参数命名更清晰
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseWrapperDto<TEntity> extends BaseResponse {

    /**
     * 响应code
     */
    @Builder.Default
    private String code = ResponseCodeEnum.RESP_CODE_0000.getCode();

    /**
     * 响应信息（展示给用户的信息）
     */
    @Builder.Default
    private String msg = "";

    /**
     * 响应信息（展示给用户的信息）
     */
    @Builder.Default
    private String message = "";

    /**
     * 业务实体
     */
    private TEntity data;

    /**
     * 请求唯一id(跟踪id)
     */
    private String traceId;

    /**
     * 真实的失败原因
     */
    private Object realErrorMsg;

    /**
     * 创建成功响应的静态方法
     */
    public static <T> ResponseWrapperDto<T> success(T data) {
        return ResponseWrapperDto.<T>builder()
                .code(ResponseCodeEnum.RESP_CODE_0000.getCode())
                .msg("成功")
                .message("成功")
                .data(data)
                .traceId(UUID.randomUUID().toString().replace("-", ""))
                .build();
    }

    /**
     * 创建失败响应的静态方法
     */
    public static <T> ResponseWrapperDto<T> error(String code, String message) {
        return ResponseWrapperDto.<T>builder()
                .code(code)
                .msg(message)
                .message(message)
                .traceId(UUID.randomUUID().toString().replace("-", ""))
                .build();
    }

    /**
     * 创建失败响应的静态方法（使用枚举）
     */
    public static <T> ResponseWrapperDto<T> error(ResponseCodeEnum responseCode) {
        return ResponseWrapperDto.<T>builder()
                .code(responseCode.getCode())
                .msg(responseCode.getMessage())
                .message(responseCode.getMessage())
                .traceId(UUID.randomUUID().toString().replace("-", ""))
                .build();
    }
}
