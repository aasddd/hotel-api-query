package com.ceekee.hotel.query.dto;


import com.ceekee.hotel.query.dto.base.BaseRequest;
import com.ceekee.hotel.query.dto.base.ResponseWrapperDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 获取会员信息请求DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class GetCustomerReqDto extends BaseRequest<ResponseWrapperDto<GetCustomerResDto>> {

    /**
     * 会员id
     */
    private String memberId;

    /**
     * 解密后的用户id
     */
    private Long decryptedMemberId;

    @Override
    public void validate() {

    }

    @Override
    public String getHttpMethod() {
        return "";
    }
}