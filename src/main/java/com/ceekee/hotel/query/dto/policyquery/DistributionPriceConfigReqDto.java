package com.ceekee.hotel.query.dto.policyquery;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 分销价格配置请求DTO
 *
 * 改写说明：
 * 1. 继承关系简化，不使用复杂的泛型继承
 * 2. 属性名改为Java驼峰命名规范
 * 3. 在构造函数中初始化List，避免空指针
 */
@Data
@Builder
public class DistributionPriceConfigReqDto {

    /**
     * 企业ID
     */
    private Long enterpriseId;

    /**
     * 酒店ID
     */
    private Long hotelId;

    /**
     * 供应商类型列表
     */
    private List<Integer> supplierTypeList;

    /**
     * 构造函数中初始化列表
     * 改写说明：确保supplierTypeList不为null
     */
    public DistributionPriceConfigReqDto() {
        this.supplierTypeList = new ArrayList<>();
    }

    /**
     * 带参数的构造函数
     */
    public DistributionPriceConfigReqDto(Long enterpriseId, Long hotelId, List<Integer> supplierTypeList) {
        this.enterpriseId = enterpriseId;
        this.hotelId = hotelId;
        this.supplierTypeList = supplierTypeList != null ? supplierTypeList : new ArrayList<>();
    }
}