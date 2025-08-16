package com.ceekee.hotel.query.dto.policyquery;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 定价规则DTO
 * 改写说明：将C#的PricingRuleDto转换为Java实现
 */
@Data
@NoArgsConstructor
public class PricingRuleDto {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 定价规则类型（0，精细定价；1，批量定价；2，兜底定价）
     */
    private Integer pricingRuleType;

    /**
     * 酒店ID
     */
    private Long hotelId;

    /**
     * 定价优先级
     */
    private Integer pricingPriority;

    /**
     * 分销/企业ID
     */
    private Long customerId;

    /**
     * 分销/企业（0，通用；1，企业；2，分销）
     */
    private Integer customerType;

    /**
     * 供应商类型
     */
    private Integer supplierType;

    /**
     * 资源类型（星级）
     */
    private Integer straringRating;

    /**
     * 定价类型（0，顺序取卖价；1，底价PK；2，门市价）
     */
    private Integer pricingType;

    /**
     * 定价值类型（0，比例；1，加固定金额）
     */
    private Integer pricingValueType;

    /**
     * 定价值类型值
     */
    private String pricingValue;

    /**
     * 品牌(-1默认；-2单体)
     */
    private Integer brandCode;

    /**
     * 多晚
     */
    private String multNight;

    /**
     * 价格类型（0，分销价；1，会员价；2，自营；3，协议价；4，0订高查会员价定价(美团)；5，0订高查分销价定价；6，卡池会员价；7，未产单酒店）
     */
    private Integer priceType;

    /**
     * 价格范围列表
     */
    private List<PriceRangeModel> priceRangeList;

    /**
     * 是否屏蔽零毛利(0否1是)
     */
    private Integer isShieldGross;

    /**
     * 酒店推荐等级(0其它，5-金牌，6特牌)
     */
    private Integer recommendLevel;

    /**
     * 城市类型(0其它城市，1一线城市，2二线城市)
     */
    private Integer cityType;

    /**
     * 早餐(-1未选；0无早、1单早、2双早、20其它)
     */
    private String breakfast;
}