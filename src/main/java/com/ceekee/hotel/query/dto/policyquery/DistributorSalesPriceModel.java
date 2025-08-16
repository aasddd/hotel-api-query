package com.ceekee.hotel.query.dto.policyquery;


import com.ceekee.hotel.query.enums.SalesPriceTypeEnum;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分销卖价模式
 * 改写说明：将C#的DistributorSalesPriceModel转换为Java实现
 */
@Data
@NoArgsConstructor
public class DistributorSalesPriceModel {

    /**
     * 分销商ID
     */
    private Long partnerId;

    /**
     * 是否卖价模式
     */
    private Boolean isSalesPriceModel;

    /**
     * 卖价模式类型
     */
    private SalesPriceTypeEnum salesPriceModelType;

    /**
     * 供应商卖价模式下，用的是哪个供应商的卖价
     */
    private SupplierTypeEnum supplierType;

    /**
     * 是否要推送房型政策到大师那边
     */
    private Boolean isPushRoomAndPolicy;

    /**
     * 是否可以缓存
     */
    private Boolean isSetCatch;

    /**
     * 渠道ID
     */
    private Integer refId;
}
