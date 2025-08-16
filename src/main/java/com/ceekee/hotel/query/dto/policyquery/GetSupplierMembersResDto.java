package com.ceekee.hotel.query.dto.policyquery;


import com.ceekee.hotel.query.dto.base.BaseResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 获取供应商会员响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetSupplierMembersResDto extends BaseResponse {

    /**
     * 供应商会员列表
     * 改写说明：属性名从List改为list，符合Java命名规范
     */
    private List<SupplierMember> list;

}