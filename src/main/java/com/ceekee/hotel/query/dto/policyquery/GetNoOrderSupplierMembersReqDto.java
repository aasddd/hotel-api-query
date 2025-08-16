package com.ceekee.hotel.query.dto.policyquery;

import com.ceekee.hotel.query.dto.base.ApiBaseRequestDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 获取无订单供应商会员请求DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetNoOrderSupplierMembersReqDto extends ApiBaseRequestDto<GetNoOrderSupplierMembersResDto> {

    /**
     * 手机号
     */
    private String phoneNumber;

    /**
     * 酒店Id
     */
    private Long hotelId;

    /**
     * 供应商类型列表
     */
    private List<Integer> supplierTypes;

    /**
     * 获取指定供应商套卡会员的记录数，不指定默认获取1个套卡会员
     */
    private List<SupplierRecordCount> supplierRecordCounts;

}
