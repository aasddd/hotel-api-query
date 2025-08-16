package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 保险详细
 */
@Data
@NoArgsConstructor
public class InsureProductDetail {
    /**
     * 产品名称
     */
    private String productName;

    /**
     * 产品详细描述
     */
    private String productDesc;

    /**
     * 赔付比例
     */
    private String payFor;
}