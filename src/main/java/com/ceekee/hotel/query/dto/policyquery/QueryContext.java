package com.ceekee.hotel.query.dto.policyquery;

import com.ceekee.hotel.query.dto.SupplierHotelWithoutTrustNoConfig;
import com.ceekee.hotel.query.dto.priceconfig.PriceConfigInfo;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 查询上下文对象
 * 改写说明：使用Builder模式替代原来的多个分散变量
 */
@Data
@Builder
public class QueryContext {
    private String guid;
    private BigDecimal timeOutOfSeconds;
    private StringBuilder monitorLog;
    private long startTime;
    private long totalStartTime;

    private List<SupplierMember> supplierMemberInfos;
    private List<SearchCompanyMemberResDto> supplierTrustInfos;
    private List<SearchCompanyMemberResDto> pricingSupplierTrustInfos;
    private List<PriceConfigInfo> distributionPriceConfigs;

    private boolean isCtripCouponUsable;
    private boolean isTryToFetchFromCacheQueryPolicies;
    private boolean isTestMember;
    private boolean isSearchPriceOptimize;

    private List<SupplierHotelWithoutTrustNoConfig> supplierHotelWithoutTrustNoConfigs;
    // 新增字段
    private boolean hotelShieldForDistributionSwitchCacheKey;

    // 修正recordTime方法的输出格式
    public void recordTime(String operation) {
        long elapsed = System.currentTimeMillis() - startTime;
        monitorLog.append(operation).append("：").append(elapsed).append("。\n");
        startTime = System.currentTimeMillis();
    }
}