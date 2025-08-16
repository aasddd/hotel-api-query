package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 保险信息
 */
@Data
@NoArgsConstructor
public class InsureInfo {
    /**
     * 保险标题
     */
    private String insureTitle;

    /**
     * 保险描述
     */
    private String insureDesc;

    /**
     * 保险子描述
     */
    private String insureSubDesc;

    /**
     * 保险亮点
     */
    private List<String> insureHighLights;

    /**
     * 保险产品信息
     */
    private List<InsureProductDetail> productDetails;

    /**
     * 保险备注
     */
    private List<String> insureNotes;
}