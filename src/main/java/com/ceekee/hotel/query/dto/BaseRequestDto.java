package com.ceekee.hotel.query.dto;


import com.ceekee.hotel.query.common.AESEncryptUtil;
import com.ceekee.hotel.query.enums.LanguageType;
import com.ceekee.hotel.query.enums.PlatEnum;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.util.UUID;

/**
 * 请求体基类
 */
@Data
public class BaseRequestDto {

    /**
     *
     */
    private String token;

    /**
     * 会员Id
     */
    @NotBlank
    private String memberId;

    /**
     * 版本号
     */
    private String version;

    /**
     * 平台id
     */
    private Integer platId;

    /**
     * 渠道id
     */
    private Integer refId;

    /**
     * 客户端请求的IP
     */
    private String clientIp;

    /**
     * 上一个请求客户端IP
     */
    private String fRequestClientIp;

    /**
     *
     */
    private String traceId = UUID.randomUUID().toString().replace("-", "");

    /**
     * 语言
     */
    private LanguageType languageType = LanguageType.ZH_CN;

    /**
     * 已解密会员ID
     * @return
     */
    public Long getDecryptedMemberId() {
        // 注意：这里需要实现 AESEncryptUtil.AESDecrypt 的 Java 版本
         return Long.valueOf(AESEncryptUtil.AESDecrypt(memberId));
    }

    /**
     * 是否分销
     * @return
     */
    public Boolean isDistribution() {
        return PlatEnum.DISTRIBUTION.getValue()== this.platId;
    }

    /**
     * 是否分销或大学
     * @return
     */
    public Boolean isDistributionOrUniversity() {
        return PlatEnum.DISTRIBUTION.getValue() == this.platId || refId == 149 || refId == 192 || refId == 204;
    }
}