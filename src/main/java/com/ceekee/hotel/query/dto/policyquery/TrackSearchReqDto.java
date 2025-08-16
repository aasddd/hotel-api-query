package com.ceekee.hotel.query.dto.policyquery;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 跟踪搜索请求DTO
 * 改写说明：将C#的TrackSearchReq转换为Java实现
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackSearchReqDto {

    /**
     * 酒店ID
     */
    private Long hotelId;

    /**
     * 企业ID
     */
    private Long enterpriseId;

    /**
     * 天数
     */
    private Integer days;

}