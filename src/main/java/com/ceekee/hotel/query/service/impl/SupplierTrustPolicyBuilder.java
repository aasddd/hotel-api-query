package com.ceekee.hotel.query.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.ceekee.hotel.query.common.PublicConfigHelper;
import com.ceekee.hotel.query.dto.GetCustomerResDto;
import com.ceekee.hotel.query.dto.UsingOtherCardRatioDto;
import com.ceekee.hotel.query.dto.policyquery.SearchCompanyMemberResDto;
import com.ceekee.hotel.query.dto.policyquery.SupplierTrustCoverPolicy;
import com.ceekee.hotel.query.dto.room.SupplierTrustInfoModel;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 托管策略构建器
 */
@Slf4j
@Component
public class SupplierTrustPolicyBuilder {

    @Autowired
    private PublicConfigHelper publicConfigHelper;

    /**
     * 托管价格查询逻辑
     * 有托管的话，托管卡折扣不是最低折扣卡，卖价用自己卡的卖价，底价用最低折扣卡的底价
     * 没有托管的话，底价用最低折扣卡的底价，卖价走PK逻辑
     *
     * @param supplierTrustInfos 供应商托管信息列表
     * @param supplierType 供应商类型
     * @param customerInfo 客户信息
     * @param refId 渠道ID
     * @param isDistribution 是否分销
     * @param isFromCreateJob 是否来自创建任务
     * @param isGoLowerTrust 是否走更低的托管
     * @return 托管策略结果
     */
    public SupplierTrustCoverPolicy buildCoverPolicy(List<SearchCompanyMemberResDto> supplierTrustInfos,
                                                     Integer supplierType,
                                                     GetCustomerResDto customerInfo,
                                                     Integer refId,
                                                     boolean isDistribution,
                                                     boolean isFromCreateJob,
                                                     Boolean isGoLowerTrust) {

        SupplierTrustCoverPolicy resp = new SupplierTrustCoverPolicy();
        resp.setSupplierTrustInfos(new ArrayList<>());

        // 检查输入参数
        if (CollUtil.isEmpty(supplierTrustInfos) ||
                supplierTrustInfos.stream().noneMatch(item -> Objects.equals(item.getSupplierType(), supplierType))) {
            return resp;
        }

        // 托管价格查询逻辑
        // 有托管的话，托管卡折扣不是最低折扣卡，卖价用自己卡的卖价，底价用最低折扣卡的底价
        // 没有托管的话，底价用最低折扣卡的底价，卖价走PK逻辑
        if (CollUtil.isNotEmpty(supplierTrustInfos)) {

            // 查找自己的托管信息（已签约的）
            SearchCompanyMemberResDto selfTrustInfo = supplierTrustInfos.stream()
                    .filter(x -> Objects.equals(x.getSupplierType(), supplierType) && Boolean.TRUE.equals(x.getIsSigned()))
                    .findFirst().orElse(null);

            // 查找更低折扣的托管信息（未签约的，通常折扣更低）
            SearchCompanyMemberResDto lowerTrustInfo = supplierTrustInfos.stream()
                    .filter(x -> Objects.equals(x.getSupplierType(), supplierType) && !Boolean.TRUE.equals(x.getIsSigned()))
                    .findFirst().orElse(null);

            // 情况1：没有自己的托管卡，或者（不是分销且是创建任务且要走更低托管）
            if (selfTrustInfo == null || (!isDistribution && isFromCreateJob && Boolean.TRUE.equals(isGoLowerTrust))) {

                boolean isUseOtherCard = false;

                // 分销都走套卡
                if (isDistribution) {
                    isUseOtherCard = true;
                } else {
                    // 检查是否允许使用其他卡的配置
                    Map<SupplierTypeEnum, Boolean> usingOtherCardConfig = getUsingOtherCardWhenNonSignedDic();
                    Boolean isUsableByOtherCardFromSupplier = usingOtherCardConfig.get(SupplierTypeEnum.valueOf(supplierType));
                    if (isUsableByOtherCardFromSupplier != null) {
                        isUseOtherCard = isUsableByOtherCardFromSupplier;
                    }
                }

                // 锦江、如家，只放二分之一的量套卡，二分之一的量走分销
                // 华住都走套卡，之前的策略
                if (isUseOtherCard) {
                    if (lowerTrustInfo == null) {
                        return resp;
                    }

                    resp.setSupplierTrustInfo(buildSupplierTrustInfoModel(lowerTrustInfo));
                    resp.getSupplierTrustInfos().add(resp.getSupplierTrustInfo());
                }
            } else {
                // 情况2：有自己的托管卡

                // 获取不套卡的企业ID列表
                List<Long> noCoverEnterpriseIds = publicConfigHelper.getNoCoverEnterpriseIds();

                // 检查是否需要套更低折扣的卡
                if (lowerTrustInfo != null &&
                        selfTrustInfo.getPriceDiscount() != null &&
                        lowerTrustInfo.getPriceDiscount() != null &&
                        selfTrustInfo.getPriceDiscount().compareTo(lowerTrustInfo.getPriceDiscount()) > 0 && // 自己的折扣比套卡的折扣高（价格更贵）
                        selfTrustInfo.getSupplierMember() == null && // 没有绑定供应商会员
                        !noCoverEnterpriseIds.contains(customerInfo.getEnterpriseId()) && // 企业不在不套卡列表中
                        (isDuringTimeForUsingOtherCard(SupplierTypeEnum.valueOf(supplierType)) || !Boolean.TRUE.equals(selfTrustInfo.getIsSelf())) // 在套卡时间内或者不是自有卡
                ) {

                    // 使用自己的卡作为主卡
                    resp.setSupplierTrustInfo(buildSupplierTrustInfoModel(selfTrustInfo));
                    resp.getSupplierTrustInfos().add(resp.getSupplierTrustInfo());

                    // 查套低折卡的价格
                    resp.setOtherSupplierTrustInfo(buildSupplierTrustInfoModel(lowerTrustInfo));
                    resp.getSupplierTrustInfos().add(resp.getOtherSupplierTrustInfo());

                } else {
                    // 只使用自己的托管卡
                    SupplierTrustInfoModel trustInfo = buildSupplierTrustInfoModel(selfTrustInfo);

                    // 如果是自有卡且有绑定的供应商会员，设置会员信息
                    if (Boolean.TRUE.equals(selfTrustInfo.getIsSelf()) && selfTrustInfo.getSupplierMember() != null) {
                        trustInfo.setPhone(selfTrustInfo.getSupplierMember().getSupplierMemberPhone());
                        trustInfo.setSupplierMemberId(selfTrustInfo.getSupplierMember().getSupplierMemberId());
                        trustInfo.setSupplierMemberLevel(selfTrustInfo.getSupplierMember().getMemberLevel());
                        trustInfo.setIsBindedToCompany(selfTrustInfo.getSupplierMember().getIsBindedToCompany());
                        trustInfo.setSupplierType(selfTrustInfo.getSupplierType());
                    }

                    resp.setSupplierTrustInfo(trustInfo);
                    resp.getSupplierTrustInfos().add(trustInfo);
                }
            }
        }

        return resp;
    }

    /**
     * 构建供应商托管信息模型
     */
    private SupplierTrustInfoModel buildSupplierTrustInfoModel(SearchCompanyMemberResDto trustInfo) {
        SupplierTrustInfoModel model = new SupplierTrustInfoModel();
        model.setIsSigned(trustInfo.getIsSigned());
        model.setMembershipPrice(trustInfo.getMembershipPrice());
        model.setCompanyCardNo(trustInfo.getCardNo());
        model.setExtendedInfo(trustInfo.getExtendedInfo());
        model.setPriceDiscount(trustInfo.getPriceDiscount());
        model.setIsSelf(trustInfo.getIsSelf());
        model.setSupplierType(trustInfo.getSupplierType());
        model.setIsSMEBorrow(trustInfo.getIsSMEBorrow());
        return model;
    }

    /**
     * 获取无签约时是否使用其他卡的配置字典
     * 对应C#代码中的 IsUsingOtherCardWhenNonSignedDic() 方法
     */
    private Map<SupplierTypeEnum, Boolean> getUsingOtherCardWhenNonSignedDic() {
        Map<SupplierTypeEnum, Boolean> configMap = new HashMap<>();

        // 根据配置或业务规则设置各供应商是否允许使用其他卡
        // 这里需要根据实际的业务配置来实现
        try {
            // 可以从配置中心获取，或者根据具体业务规则设置
            // 示例配置：
            configMap.put(SupplierTypeEnum.HUA_ZHU, true);
            configMap.put(SupplierTypeEnum.JIN_JIANG, true);
            configMap.put(SupplierTypeEnum.RU_JIA, true);
            // 其他供应商根据需要配置...

        } catch (Exception e) {
            log.warn("获取供应商套卡配置失败，使用默认配置", e);
        }

        return configMap;
    }

    /**
     * 判断是否在套卡时间内
     * 对应C#代码中的 IsDuringTimeForUsingOtherCard 方法
     */
    private boolean isDuringTimeForUsingOtherCard(SupplierTypeEnum supplierType) {
        try {
            // 获取套卡比例配置
            List<UsingOtherCardRatioDto> ratioConfigs = publicConfigHelper.usingOtherCardRatio();
            if (CollUtil.isEmpty(ratioConfigs)) {
                return true; // 如果没有配置，默认允许
            }

            // 查找对应供应商的配置
            Optional<UsingOtherCardRatioDto> supplierConfig = ratioConfigs.stream()
                    .filter(config -> config.getSupplierType() == supplierType.getValue())
                    .findFirst();

            if (supplierConfig.isPresent()) {
                UsingOtherCardRatioDto config = supplierConfig.get();
                BigDecimal ratio = config.getUsingOtherCardRatio();
                if (ratio != null && ratio.compareTo(BigDecimal.valueOf(100)) >= 0) {
                    return true;
                }
                // 随机判断，小数精度支持
                BigDecimal randomValue = BigDecimal.valueOf(Math.random() * 100);
                return randomValue.compareTo(ratio) < 0;
            }

            return true; // 默认允许

        } catch (Exception e) {
            log.warn("判断套卡时间失败，默认允许套卡", e);
            return true;
        }
    }

    /**
     * 构建定价托管策略
     * 集团定价，如果没有托管信息且没有套卡则需要套一张卡去查询走定价
     *
     * @param pricingSupplierTrustInfos 定价供应商托管信息列表
     * @param supplierType 供应商类型
     * @param isFromCreateJob 是否来自创建任务
     * @return 定价托管策略结果
     */
    public SupplierTrustCoverPolicy buildPricingCoverPolicy(List<SearchCompanyMemberResDto> pricingSupplierTrustInfos,
                                                            SupplierTypeEnum supplierType,
                                                            boolean isFromCreateJob) {

        SupplierTrustCoverPolicy resp = new SupplierTrustCoverPolicy();
        resp.setSupplierTrustInfos(new ArrayList<>());

        // 检查输入参数
        if (CollUtil.isEmpty(pricingSupplierTrustInfos) ||
                pricingSupplierTrustInfos.stream().noneMatch(item -> Objects.equals(item.getSupplierType(), supplierType.getValue())) ||
                isFromCreateJob) {
            return resp;
        }

        // 筛选出当前供应商类型的定价托管信息
        List<SearchCompanyMemberResDto> pricingTrustInfos = pricingSupplierTrustInfos.stream()
                .filter(x -> Objects.equals(x.getSupplierType(), supplierType.getValue()) && Boolean.TRUE.equals(x.getIsPricing()))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(pricingTrustInfos)) {
            return resp;
        }

        // 随机选择一张定价卡
        Random random = new Random();
        int randomIndex = random.nextInt(pricingTrustInfos.size());
        SearchCompanyMemberResDto pricingTrustInfo = pricingTrustInfos.get(randomIndex);

        // 构建定价托管信息
        SupplierTrustInfoModel trustInfoModel = new SupplierTrustInfoModel();
        trustInfoModel.setIsSigned(pricingTrustInfo.getIsSigned());
        trustInfoModel.setMembershipPrice(pricingTrustInfo.getMembershipPrice());
        trustInfoModel.setCompanyCardNo(pricingTrustInfo.getCardNo());
        trustInfoModel.setExtendedInfo(pricingTrustInfo.getExtendedInfo());
        trustInfoModel.setIsSelf(pricingTrustInfo.getIsSelf());
        trustInfoModel.setPriceDiscount(pricingTrustInfo.getPriceDiscount());
        trustInfoModel.setSupplierType(supplierType.getValue());
        trustInfoModel.setIsPricing(pricingTrustInfo.getIsPricing());

        resp.setSupplierTrustInfo(trustInfoModel);
        resp.getSupplierTrustInfos().add(trustInfoModel);

        return resp;
    }
}
