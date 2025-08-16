package com.ceekee.hotel.query.dto.priceconfig;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 价格配置信息
 * 改写说明：类名修正拼写错误 PriceConifgInfo -> PriceConfigInfo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceConfigInfo {

    /**
     * 价格类型(-1、不输出；0、协议价；1、分销价；2、普通会员价；3、个人会员价；4、卡池会员价；5、自营)
     */
    private String priceType;

    /**
     * 供应商类型
     */
    private Integer supplierType;

    /**
     * 发票类型
     */
    private String invoiceType;

    /**
     * 是否用于参考库存，主要用于政策合并后参考携程美团集团的库存
     */
    @Builder.Default
    private Boolean isForReferToStock = false;
}