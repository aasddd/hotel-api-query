package com.ceekee.hotel.query.dto.policyquery;


import com.ceekee.hotel.query.dto.base.ApiBaseRequestDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 获取供应商会员请求DTO
 * 改写说明：继承关系改为组合，避免复杂的泛型继承
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetSupplierMembersReqDto extends ApiBaseRequestDto<GetSupplierMembersResDto> {

    /**
     * 手机号
     */
    private String phoneNumber;

    /**
     * 手机号提供方
     */
    @Builder.Default
    private Integer phoneProvider = 1;

    /**
     * 供应商类型列表
     */
    private List<Integer> supplierTypes;

    /**
     * 获取指定供应商套卡会员的记录数，不指定默认获取1个套卡会员
     */
    private List<SupplierRecordCount> supplierRecordCounts;

}
