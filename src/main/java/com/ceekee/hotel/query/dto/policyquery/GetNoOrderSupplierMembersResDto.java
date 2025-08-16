package com.ceekee.hotel.query.dto.policyquery;

import com.ceekee.hotel.query.dto.base.BaseResponse;
import lombok.Data;

import java.util.List;

@Data
public class GetNoOrderSupplierMembersResDto extends BaseResponse {

    private List<NoOrderSupplierMember> list;
}
