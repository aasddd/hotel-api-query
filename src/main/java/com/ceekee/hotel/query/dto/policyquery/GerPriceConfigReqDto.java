package com.ceekee.hotel.query.dto.policyquery;


import com.ceekee.hotel.query.dto.base.BaseRequest;
import lombok.*;

/**
 * 获取价格配置请求DTO
 * 改写说明：将C#的GerPriceConfigReqDto转换为Java实现
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GerPriceConfigReqDto extends BaseRequest<GerPriceConfigResDto> {

    /**
     * 客户类型
     */
    private Integer customerType;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 酒店ID
     */
    private Long hotelId;

    /**
     * 城市代码
     */
    private Long cityCode;

    @Override
    public void validate() {
        // 实现参数验证逻辑
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("客户ID不能为空且必须大于0");
        }

        if (hotelId == null || hotelId <= 0) {
            throw new IllegalArgumentException("酒店ID不能为空且必须大于0");
        }

        if (cityCode == null || cityCode <= 0) {
            throw new IllegalArgumentException("城市代码不能为空且必须大于0");
        }
    }

    @Override
    public String getHttpMethod() {
        return "POST";
    }
}