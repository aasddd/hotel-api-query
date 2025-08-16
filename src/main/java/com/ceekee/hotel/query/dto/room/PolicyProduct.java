package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 政策产品
 */
@Data
@NoArgsConstructor
public class PolicyProduct {
    private String productTag;
    private ProductTagTips productTagTips;
}
