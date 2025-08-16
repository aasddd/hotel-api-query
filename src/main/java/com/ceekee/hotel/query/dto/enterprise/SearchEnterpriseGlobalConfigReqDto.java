package com.ceekee.hotel.query.dto.enterprise;

import com.ceekee.hotel.query.dto.BaseRequestDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class SearchEnterpriseGlobalConfigReqDto  extends BaseRequestDto {
    /**
     * 企业id
     */
    private Long enterpriseId;

    /**
     * 会员id
     */
    private String memberId;

    /**
     * 解密后的用户id
     */
    private Long decryptedMemberId;

}
