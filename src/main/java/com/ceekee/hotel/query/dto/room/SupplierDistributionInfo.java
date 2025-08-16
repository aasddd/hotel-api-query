package com.ceekee.hotel.query.dto.room;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 供应商分销信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SupplierDistributionInfo {

    private String cardNo;

    public SupplierDistributionInfo deepCopy() {
        return SupplierDistributionInfo.builder()
                .cardNo(this.cardNo)
                .build();
    }
}
