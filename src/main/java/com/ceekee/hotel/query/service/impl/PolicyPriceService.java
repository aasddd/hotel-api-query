package com.ceekee.hotel.query.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ceekee.hotel.query.common.PolicyHelper;
import com.ceekee.hotel.query.dto.GetRoomListReqDto;
import com.ceekee.hotel.query.dto.SupplierHotelMappingModel;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigResDto;
import com.ceekee.hotel.query.dto.room.HotelRoomDynamicConfigRes;
import com.ceekee.hotel.query.dto.room.PolicyMappingInfoModel;
import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;
import com.ceekee.hotel.query.dto.room.RoomTypePolicyInfo;
import com.ceekee.hotel.query.enums.InvoiceTitleEnum;
import com.ceekee.hotel.query.enums.PolicyUsageEnum;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import com.ceekee.hotel.query.utils.ConstantDatas;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PolicyPriceService {

    /**
     * 合并政策价格
     * 对应C#的MergePolicyPrices方法
     */
    public List<RoomTypePolicyInfo> mergePolicyPrices(GetRoomListReqDto reqDto,
                                                      RoomTypeInfoDto roomTypeInfo,
                                                      List<SupplierHotelMappingModel> hotelmapping,
                                                      boolean groupStockReferTo,
                                                      GetEnterprisePriceConfigResDto priceConfig,
                                                      HotelRoomDynamicConfigRes ceekeeSelfHotelRefInfo) {

        List<RoomTypePolicyInfo> groupPoliciesResult = new ArrayList<>();
        List<RoomTypePolicyInfo> policyInfoList = roomTypeInfo.getPolicyInfos();

        if (CollUtil.isEmpty(hotelmapping)) {
            return groupPoliciesResult;
        }

        SupplierHotelMappingModel groupMapping = hotelmapping.stream()
                .filter(n -> ConstantDatas.GROUP_SUPPLIER.stream()
                        .anyMatch(supplier -> Objects.equals(supplier.getValue(), n.getSupplierType())))
                .findFirst()
                .orElse(null);

        List<RoomTypePolicyInfo> hasRoomsPolicies = policyInfoList.stream()
                .filter(item -> item.getRemainingRoomCount() > 0)
                .collect(Collectors.toList());

        List<RoomTypePolicyInfo> noRoomsPolicies = policyInfoList.stream()
                .filter(item -> item.getRemainingRoomCount() <= 0)
                .collect(Collectors.toList());

        // 特殊政策
        List<RoomTypePolicyInfo> allSpecialPolicies = hasRoomsPolicies.stream()
                .filter(PolicyHelper::isGiftPolicy)
                .collect(Collectors.toList());

        // 非特殊政策
        List<RoomTypePolicyInfo> allCommonPolicies = hasRoomsPolicies.stream()
                .filter(item -> !PolicyHelper.isGiftPolicy(item))
                .collect(Collectors.toList());

        if (CollUtil.isNotEmpty(allCommonPolicies)) {
            List<Integer> breakfastrs = hasRoomsPolicies.stream()
                    .map(RoomTypePolicyInfo::getBreakfast)
                    .distinct()
                    .collect(Collectors.toList());

            for (Integer breakfastr : breakfastrs) {
                List<RoomTypePolicyInfo> curBreakfastrPoliciesResult = new ArrayList<>();

                // 可以定底价和卖价的政策
                Map<String, List<RoomTypePolicyInfo>> sameCommonPoliciesGroup;
                Map<String, List<RoomTypePolicyInfo>> noRoomsPoliciesGroup;

                if (Objects.equals(priceConfig.getProductPriceConfig().getInvoiceType(), InvoiceTitleEnum.SUPPLIER_INVOICE.getValue())) {
                    sameCommonPoliciesGroup = allCommonPolicies.stream()
                            .filter(x -> Objects.equals(x.getBreakfast(), breakfastr))
                            .collect(Collectors.groupingBy(item ->
                                    item.getCancelRule().hashCode() + "_" + item.getInvoiceType().hashCode()));

                    noRoomsPoliciesGroup = noRoomsPolicies.stream()
                            .filter(x -> Objects.equals(x.getBreakfast(), breakfastr))
                            .collect(Collectors.groupingBy(item ->
                                    item.getSupplierType() + "_" + item.getCancelRule() + "_" + item.getInvoiceType().hashCode()));
                } else {
                    sameCommonPoliciesGroup = allCommonPolicies.stream()
                            .filter(x -> Objects.equals(x.getBreakfast(), breakfastr))
                            .collect(Collectors.groupingBy(item ->
                                    String.valueOf(item.getCancelRule().hashCode())));

                    noRoomsPoliciesGroup = noRoomsPolicies.stream()
                            .filter(x -> Objects.equals(x.getBreakfast(), breakfastr))
                            .collect(Collectors.groupingBy(item ->
                                    item.getSupplierType() + "_" + item.getCancelRule()));
                }

                if (CollUtil.isNotEmpty(sameCommonPoliciesGroup)) {
                    for (Map.Entry<String, List<RoomTypePolicyInfo>> currentSamePolicy : sameCommonPoliciesGroup.entrySet()) {
                        List<RoomTypePolicyInfo> sameCommonPolicies = currentSamePolicy.getValue();

                        // 自营酒店参考主要供应商的库存
                        refInventoryForCeekeeSelfHotel(sameCommonPolicies, allCommonPolicies, noRoomsPoliciesGroup, priceConfig, ceekeeSelfHotelRefInfo);

                        // 最低结算价格的政策
                        RoomTypePolicyInfo lowestSettlePricePolicy = null;

                        if (sameCommonPolicies.stream().anyMatch(n -> n.getSalesPrice() > 0)) {
                            lowestSettlePricePolicy = sameCommonPolicies.stream()
                                    .filter(x -> x.getBreakfast() >= breakfastr &&
                                            (Objects.equals(x.getPolicyUsage(), PolicyUsageEnum.NORMAL.getValue()) ||
                                                    Objects.equals(x.getPolicyUsage(), PolicyUsageEnum.HazhuPriceReferToCtrip.getValue())))
                                    .sorted(Comparator.comparing(RoomTypePolicyInfo::getSalesPrice)
                                            .thenComparing(RoomTypePolicyInfo::isMemberPriceApi, Comparator.reverseOrder())
                                            .thenComparing(RoomTypePolicyInfo::isRealHostedPrice)
                                            .thenComparing(RoomTypePolicyInfo::getSupplierMemberId, Comparator.reverseOrder())
                                            .thenComparing(x -> x.getPolicyId().hashCode()))
                                    .findFirst()
                                    .map(RoomTypePolicyInfo::copy)
                                    .orElse(null);
                        } else {
                            lowestSettlePricePolicy = sameCommonPolicies.stream()
                                    .filter(x -> x.getBreakfast() >= breakfastr &&
                                            (Objects.equals(x.getPolicyUsage(), PolicyUsageEnum.NORMAL.getValue()) ||
                                                    Objects.equals(x.getPolicyUsage(), PolicyUsageEnum.HazhuPriceReferToCtrip.getValue()))).min(Comparator.comparing(RoomTypePolicyInfo::getCeeKeeCostPrice)
                                            .thenComparing(RoomTypePolicyInfo::isMemberPriceApi, Comparator.reverseOrder())
                                            .thenComparing(RoomTypePolicyInfo::isRealHostedPrice)
                                            .thenComparing(RoomTypePolicyInfo::getSupplierMemberId, Comparator.reverseOrder())
                                            .thenComparing(x -> x.getPolicyId().hashCode()))
                                    .map(RoomTypePolicyInfo::copy)
                                    .orElse(null);
                        }

                        if (lowestSettlePricePolicy == null || StrUtil.isEmpty(lowestSettlePricePolicy.getPolicyName())) {
                            continue;
                        }

                        lowestSettlePricePolicy.setBreakfast(breakfastr);

                        List<PolicyMappingInfoModel> policyMappings = sameCommonPolicies.stream()
                                .filter(x -> !x.isPricing() &&
                                        (Objects.equals(x.getPolicyUsage(), PolicyUsageEnum.NORMAL.getValue()) ||
                                                Objects.equals(x.getPolicyUsage(), PolicyUsageEnum.HazhuPriceReferToCtrip.getValue())))
                                .map(x -> {
                                    PolicyMappingInfoModel policyMappingInfoModel = new PolicyMappingInfoModel();
                                    policyMappingInfoModel.setPolicyId(x.getPolicyId());
                                    policyMappingInfoModel.setSettlePrice(x.getSettlePrice());
                                    policyMappingInfoModel.setSupplierType(x.getSupplierType());
                                    policyMappingInfoModel.setSupplierPolicyId(x.getSupplierRoomPolicyInfo().getPolicyId());
                                    policyMappingInfoModel.setLongPolicyId(x.getLongPolicyId());
                                    policyMappingInfoModel.setCeeKeeCostPrice(x.getCeeKeeCostPrice());
                                    policyMappingInfoModel.setIsRealHostedPrice(x.isRealHostedPrice());
                                    policyMappingInfoModel.setIsMemberPriceApi(x.isMemberPriceApi());
                                    policyMappingInfoModel.setSupplierMemberId(x.getSupplierMemberId());
                                    policyMappingInfoModel.setPolicyTags(x.getPolicyTags());
                                    policyMappingInfoModel.setOrderParams(x.getOrderParams());
                                    policyMappingInfoModel.setUnifiedPriceType(x.getUnifiedPriceType());
                                    policyMappingInfoModel.setGoodsTag(x.getGoodsTag());
                                    policyMappingInfoModel.setPromotion(x.getPromotion());
                                    policyMappingInfoModel.setIsInstantConfirmation(x.isInstantConfirmation());
                                    RoomTypePolicyInfo dp = x.copy();
                                    dp.getPolicyMappings().clear();
                                    dp.setRoomName(roomTypeInfo.getName());
                                    policyMappingInfoModel.setRoomTypePolicyInfo(reqDto.getIsBookCheck() ? dp : null);
                                    return policyMappingInfoModel;
                                }).collect(Collectors.toList());
                        lowestSettlePricePolicy.setPolicyMappings(policyMappings);
                        curBreakfastrPoliciesResult.add(lowestSettlePricePolicy);
                    }
                }

                groupPoliciesResult.addAll(curBreakfastrPoliciesResult);
            }
        }

        if (CollUtil.isNotEmpty(allSpecialPolicies)) {
            allSpecialPolicies.forEach(policy -> {
                addSelfPolicyIntoPolicyMappings(policy, reqDto);
            });
            groupPoliciesResult.addAll(allSpecialPolicies.stream()
                    .filter(x -> Objects.equals(x.getPolicyUsage(), PolicyUsageEnum.NORMAL.getValue()))
                    .collect(Collectors.toList()));
        }

        return groupPoliciesResult;
    }

    /**
     * 将自身的政策加入到政策mapping中
     * 对应C#的AddSelfPolicyIntoPolicyMappings方法
     */
    private void addSelfPolicyIntoPolicyMappings(RoomTypePolicyInfo policy, GetRoomListReqDto reqDto) {
        if (policy.getPolicyMappings() == null) {
            policy.setPolicyMappings(new ArrayList<>());
        }

        RoomTypePolicyInfo dp = policy.copy();
        dp.getPolicyMappings().clear();

        PolicyMappingInfoModel policyMappingInfoModel = new PolicyMappingInfoModel();
        policyMappingInfoModel.setPolicyId(policy.getPolicyId());
        policyMappingInfoModel.setSettlePrice(policy.getSettlePrice());
        policyMappingInfoModel.setSupplierType(policy.getSupplierType());
        policyMappingInfoModel.setSupplierPolicyId(policy.getSupplierRoomPolicyInfo().getPolicyId());
        policyMappingInfoModel.setLongPolicyId(policy.getLongPolicyId());
        policyMappingInfoModel.setCeeKeeCostPrice(policy.getCeeKeeCostPrice());
        policyMappingInfoModel.setIsInstantConfirmation(policy.isInstantConfirmation());
        policyMappingInfoModel.setRoomTypePolicyInfo(reqDto.getIsBookCheck() ? dp : null);

        policy.getPolicyMappings().add(policyMappingInfoModel);
    }

    /**
     * 自营酒店参考主要供应商的库存
     * 对应C#的refInventoryForCeekeeSelfHotel方法
     */
    private void refInventoryForCeekeeSelfHotel(List<RoomTypePolicyInfo> sameCommonPolicies,
                                                List<RoomTypePolicyInfo> allCommonPolicies,
                                                Map<String, List<RoomTypePolicyInfo>> noRoomsPoliciesGroup,
                                                GetEnterprisePriceConfigResDto priceConfig,
                                                HotelRoomDynamicConfigRes ceekeeSelfHotelRefInfo) {
        if (ceekeeSelfHotelRefInfo == null) {
            return;
        }

        List<RoomTypePolicyInfo> ctripPolicies = sameCommonPolicies.stream()
                .filter(p -> Objects.equals(p.getSupplierType(), SupplierTypeEnum.CTRIP.getValue()))
                .collect(Collectors.toList());

        List<RoomTypePolicyInfo> meituanPolicies = sameCommonPolicies.stream()
                .filter(p -> Objects.equals(p.getSupplierType(), SupplierTypeEnum.MEI_TUAN.getValue()))
                .collect(Collectors.toList());

        List<RoomTypePolicyInfo> feizhuPolicies = sameCommonPolicies.stream()
                .filter(p -> Objects.equals(p.getSupplierType(), SupplierTypeEnum.AX_FEI_ZHU.getValue()))
                .collect(Collectors.toList());

        for (RoomTypePolicyInfo policy : sameCommonPolicies) {
            if (policy.getAutoSyncRoomStatus() != 1) {
                continue;
            }

            boolean syncCtrip = Boolean.TRUE.equals(ceekeeSelfHotelRefInfo.getSyncCtripRoom());
            boolean syncMeituan = Boolean.TRUE.equals(ceekeeSelfHotelRefInfo.getSyncMeituanRoom());
            boolean syncFeizhu = Boolean.TRUE.equals(ceekeeSelfHotelRefInfo.getSyncFeizhuRoom());

            if (Objects.equals(policy.getSupplierType(), SupplierTypeEnum.CEEKEE.getValue())) {
                List<Integer> remainingRoomCountList = new ArrayList<>();

                if (syncCtrip && CollUtil.isNotEmpty(ctripPolicies)) {
                    remainingRoomCountList.add(ctripPolicies.get(0).getRemainingRoomCount());
                }
                if (syncMeituan && CollUtil.isNotEmpty(meituanPolicies)) {
                    remainingRoomCountList.add(meituanPolicies.get(0).getRemainingRoomCount());
                }
                if (syncFeizhu && CollUtil.isNotEmpty(feizhuPolicies)) {
                    remainingRoomCountList.add(feizhuPolicies.get(0).getRemainingRoomCount());
                }

                // 如果主要供应商有库存则参考库存
                if (CollUtil.isNotEmpty(remainingRoomCountList)) {
                    int originalStock = policy.getRemainingRoomCount();
                    int maxStock = remainingRoomCountList.stream().mapToInt(Integer::intValue).max().orElse(0);
                    policy.setRemainingRoomCount(maxStock);

                    allCommonPolicies.stream()
                            .filter(p -> Objects.equals(p.getPolicyId(), policy.getPolicyId()))
                            .findFirst()
                            .ifPresent(p -> p.setRemainingRoomCount(policy.getRemainingRoomCount()));

                    log.info("refInventoryForCeekeeSelfHotel - 参考供应商有库存，原库存为：{}，参考后库存为：{}",
                            originalStock, policy.getRemainingRoomCount());
                } else {
                    String ctripkey, meituankey, feizhukey;

                    if (Objects.equals(priceConfig.getProductPriceConfig().getInvoiceType(), InvoiceTitleEnum.SUPPLIER_INVOICE.getValue())) {
                        ctripkey = SupplierTypeEnum.CTRIP.getValue() + "_" + policy.getCancelRule() + "_" + policy.getInvoiceType();
                        meituankey = SupplierTypeEnum.MEI_TUAN.getValue() + "_" + policy.getCancelRule() + "_" + policy.getInvoiceType();
                        feizhukey = SupplierTypeEnum.AX_FEI_ZHU.getValue() + "_" + policy.getCancelRule() + "_" + policy.getInvoiceType();
                    } else {
                        ctripkey = SupplierTypeEnum.CTRIP.getValue() + "_" + policy.getCancelRule();
                        meituankey = SupplierTypeEnum.MEI_TUAN.getValue() + "_" + policy.getCancelRule();
                        feizhukey = SupplierTypeEnum.AX_FEI_ZHU.getValue() + "_" + policy.getCancelRule();
                    }

                    // 主供应商有政策没有库存, 则参考库存为0, 没政策则不参考
                    if ((syncCtrip && noRoomsPoliciesGroup.containsKey(ctripkey)) ||
                            (syncMeituan && noRoomsPoliciesGroup.containsKey(meituankey)) ||
                            (syncFeizhu && noRoomsPoliciesGroup.containsKey(feizhukey))) {

                        int originalStock = policy.getRemainingRoomCount();
                        policy.setRemainingRoomCount(0);

                        allCommonPolicies.stream()
                                .filter(p -> Objects.equals(p.getPolicyId(), policy.getPolicyId()))
                                .findFirst()
                                .ifPresent(p -> p.setRemainingRoomCount(0));

                        log.info("refInventoryForCeekeeSelfHotel - 参考供应商无库存，原库存为：{}，参考后库存为：{}",
                                originalStock, policy.getRemainingRoomCount());
                    }
                }

                // 参考库存后若思客自营政策无库存则需要将sameCommonPolicies和allCommonPolicies中这个政策移除掉，防止下面把该政策作为主政策
                if (policy.getRemainingRoomCount() == 0) {
                    sameCommonPolicies.removeIf(p -> Objects.equals(p.getPolicyId(), policy.getPolicyId()));
                    allCommonPolicies.removeIf(p -> Objects.equals(p.getPolicyId(), policy.getPolicyId()));
                }
            }
        }
    }

}