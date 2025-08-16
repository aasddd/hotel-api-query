package com.ceekee.hotel.query.dto.policyquery;


import com.ceekee.hotel.query.dto.base.BaseRequest;
import lombok.*;

/**
 * 企业酒店指标请求DTO
 * 改写说明：将C#的EnterpriseHotelMetricsReqDto转换为Java实现
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnterpriseHotelMetricsReqDto extends BaseRequest<EnterpriseHotelMetricsResDto> {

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

    @Override
    public void validate() {
        // 实现参数验证逻辑
        if (hotelId == null || hotelId <= 0) {
            throw new IllegalArgumentException("酒店ID不能为空且必须大于0");
        }

        if (enterpriseId == null || enterpriseId <= 0) {
            throw new IllegalArgumentException("企业ID不能为空且必须大于0");
        }

        if (days == null || days <= 0) {
            throw new IllegalArgumentException("天数不能为空且必须大于0");
        }

        // 天数范围验证（根据业务需求调整）
        if (days > 365) {
            throw new IllegalArgumentException("查询天数不能超过365天");
        }
    }

    @Override
    public String getHttpMethod() {
        return "POST";
    }
}