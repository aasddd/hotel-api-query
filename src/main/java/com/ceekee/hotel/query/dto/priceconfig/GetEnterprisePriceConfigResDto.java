package com.ceekee.hotel.query.dto.priceconfig;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 获取企业价格配置响应DTO
 */
@Data
@NoArgsConstructor
public class GetEnterprisePriceConfigResDto {

    /**
     * 产品价格配置
     */
    private EnterpriseProductPriceConfigResDto productPriceConfig;

    /**
     * 该产品所有服务费配置
     */
    private List<EnterpriseServicePriceConfigResDto> servicePriceConfigs;

    /**
     * 该产品所有的增值产品价格配置
     */
    private List<EnterpriseIncrementPriceConfigResDto> incrementPriceConfigs;

    /**
     * 供应商资源输出配置
     */
    private List<Integer> supplierConfigs;

    /**
     * 是否显示落地价格
     */
    private boolean isShowLocalPrice;

    /**
     * 企业供应商高星资源输出配置
     */
    private List<Integer> hightStarSupplierConfigs;

    /**
     * 分销是否输出活动价格
     */
    private boolean isShowActivatedPricedForDistribution;

    /**
     * 是否屏蔽包装政策
     */
    private boolean isShieldPackageRoomType;

    /**
     * 禁用套会员政策配置
     */
    private List<Integer> disableCoverSupplierMemberConfigs;

    /**
     * 企业优惠券加价
     */
    private int enterpriseCouponAddPrice;

    /**
     * 分销自动价格配置
     */
    private DistributionAutoPriceDto distributionAutoPrice;

    /**
     * 是否屏蔽礼包包装房型
     */
    private boolean isShieldPackageRoomTypeForGift;
}