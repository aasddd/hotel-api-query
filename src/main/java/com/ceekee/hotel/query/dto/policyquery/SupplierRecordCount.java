package com.ceekee.hotel.query.dto.policyquery;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 供应商记录数配置
 * 改写说明：从内部类提取为独立类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierRecordCount {

    /**
     * 供应商类型
     */
    private Integer supplierType;

    /**
     * 会员等级获取的记录数
     */
    private List<MemberLevelRecords> memberLevelRecords;

}
