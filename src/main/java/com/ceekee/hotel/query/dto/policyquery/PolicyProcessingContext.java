package com.ceekee.hotel.query.dto.policyquery;

import com.ceekee.hotel.query.dto.GetCustomerResDto;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 政策处理上下文
 * 改写说明：将C#的PolicyProcessingContext转换为Java实现
 */
@Data
public class PolicyProcessingContext {
    private int days;
    private LocalDateTime currentTime;
    private boolean isTestMember;
    private boolean isUsePersonMemberPrice;
    private boolean isCtripGroupPrice;
    private List<Long> noShieldMeituanPolicyMemberIds;
    private List<Long> noShieldFeizhuPolicyMemberIds;
    private boolean isUseInvoicePolicyIdEnterprise;
    private GerPriceConfigResDto priceRules;
    private boolean isPushPolicyForDistribution;
    private boolean isSetCatch = true;
    private boolean isPushRoomAndPolicy;
    private DistributorSalesPriceModel distributorSalesPriceModel;
    private boolean isPushSupplierPrice = true;
    private boolean isZeroOrderHighSearch;
    private double distributionAdjustPrice;
    private Map<String, String> adjustPriceLog = new HashMap<>();
    private List<DistributionFreeCancelModel> distributionFreeCancelModels = new ArrayList<>();
    private boolean distributionNearDayHotelOrderExist;
    private GetCustomerResDto customerInfo; // 添加客户信息

}
