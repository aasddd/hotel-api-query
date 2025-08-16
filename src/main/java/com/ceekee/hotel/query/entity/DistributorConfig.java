package com.ceekee.hotel.query.entity;


import lombok.Data;
import java.time.LocalDateTime;

/**
 * 分销商配置表
 */
@Data
public class DistributorConfig {

    /**
     * 分销商Id
     */
    private Long dId;

    /**
     * 分销商名称
     */
    private String name;

    /**
     * 合作商Id
     */
    private String partnerId;

    /**
     * appkey
     */
    private String account;

    /**
     * 分销商秘钥
     */
    private String secret;

    /**
     * 加密Key
     */
    private String encryptKey;

    /**
     * 该分销商绑定的渠道Id
     */
    private Integer refId;

    /**
     * 是否有效
     */
    private Boolean isValid;

    /**
     * 创建人
     */
    private String creator;

    /**
     * 创建时间
     */
    private LocalDateTime createDate;

    /**
     * 更新人
     */
    private String updateName;

    /**
     * 更新时间
     */
    private LocalDateTime updateDate;

    /**
     * 是否配置价格
     */
    private Boolean isSettingPrice;

    /**
     * 是否推送
     */
    private Boolean isPush;

    /**
     * 平台ID
     */
    private Integer platId;

    /**
     * 外部渠道ID
     */
    private String externalCId;
}
