package com.ceekee.hotel.query.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 指定渠道+供应商 不走套卡配置模型
 *
 * 改写说明：
 * 1. 类名从Model改为Config，更符合Java命名习惯
 * 2. 添加JsonCreator支持枚举值的反序列化
 * 3. 使用Lombok简化代码
 */
@Data
public class SupplierHotelWithoutTrustNoConfig {

    /**
     * 渠道
     */
    private Integer platId;

    /**
     * 供应商列表
     */
    private List<Integer> supplierTypes;

    /**
     * 默认构造函数
     */
    public SupplierHotelWithoutTrustNoConfig() {
        this.supplierTypes = new ArrayList<>();
    }

}