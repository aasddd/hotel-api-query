package com.ceekee.hotel.query.dto.policyquery;

import com.ceekee.hotel.query.dto.room.SupplierTrustInfoModel;
import lombok.Data;

import java.util.List;

@Data
public class SupplierTrustCoverPolicy {

    /**
     * 托管信息
     */
    private SupplierTrustInfoModel supplierTrustInfo;

    /**
     * 第二次查询的托管信息
     */
    private SupplierTrustInfoModel otherSupplierTrustInfo;

    private List<SupplierTrustInfoModel> supplierTrustInfos;

}
