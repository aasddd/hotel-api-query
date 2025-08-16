package com.ceekee.hotel.query.common;

import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.dto.*;
import com.ceekee.hotel.query.dto.enterprise.EnterpriseGlobalConfigType;
import com.ceekee.hotel.query.dto.enterprise.EnterpriseGlobalConfigTypeInfo;
import com.ceekee.hotel.query.dto.enterprise.GetEnterpriseConfigListByConfigTypeReqDto;
import com.ceekee.hotel.query.dto.enterprise.GetEnterpriseConfigListByConfigTypeResDto;
import com.ceekee.hotel.query.enums.EnterpriseGlobalConfigEnum;
import com.ceekee.hotel.query.enums.ProductEnum;
import com.ceekee.hotel.query.service.CustomerApiService;
import com.ceekee.hotel.query.service.IEnterpriseConfigApiService;
import com.ceekee.hotel.query.service.IRequestDataCacheApiService;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class EnterpriseConfigBll {

    @Autowired
    private IEnterpriseConfigApiService enterpriseConfigApiService;

    @Autowired
    private CustomerApiService customerApiService;

    @Autowired
    private IRequestDataCacheApiService requestDataApiService;

    @Autowired
    private ICacheService cacheService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 获取会员单个有效的企业全局配置
     * !!!!!没有查询到会返回一个Empty实体!!!
     */
    public EnterpriseGlobalConfigTypeInfo getMemberSinglelEnterprisesConfigNew(long memberId, EnterpriseGlobalConfigEnum configType) {
        return getMemberEnterpriseConfigNew(memberId, configType).stream().findFirst().orElse(new EnterpriseGlobalConfigTypeInfo());
    }

    /**
     * 获取会员有效的企业全局配置
     */
    public List<EnterpriseGlobalConfigTypeInfo> getMemberEnterpriseConfigNew(long memberId, EnterpriseGlobalConfigEnum... configTypes) {
        try {
            GetCustomerResDto customerInfo = customerApiService.getCustomer(String.valueOf(memberId));
            return getEnterpriseGlobalConfigNew(customerInfo.getEnterpriseId(), configTypes);
        } catch (Exception e) {
            log.error("获取会员企业配置失败, memberId: {}", memberId, e);
            return new ArrayList<>();
        }
    }

    /**
     * 获取企业有效的全局配置
     */
    public List<EnterpriseGlobalConfigTypeInfo> getEnterpriseGlobalConfigNew(long enterpriseId,
                                                                             EnterpriseGlobalConfigEnum... configTypes) {
        if (configTypes == null || configTypes.length == 0) {
            return new ArrayList<>();
        }

        // 构建配置映射
        List<EnterpriseGlobalConfigMap> configMap = Arrays.stream(configTypes)
                .map(configType -> {
                    String key = "EnterpriseAllGlobalConfigs:" + enterpriseId + ":" + configType.getValue();
                    String cacheValue = cacheService.get(key);
                    List<EnterpriseGlobalConfigTypeInfo> result = null;

                    if (StringUtils.hasText(cacheValue)) {
                        try {
                            result = objectMapper.readValue(cacheValue, new TypeReference<List<EnterpriseGlobalConfigTypeInfo>>() {});
                        } catch (Exception e) {
                            log.error("解析缓存数据失败, key: {}", key, e);
                        }
                    }

                    return new EnterpriseGlobalConfigMap(configType, result);
                })
                .collect(Collectors.toList());

        // 筛选出未缓存的配置
        List<EnterpriseGlobalConfigMap> nonCacheConfigMap = configMap.stream()
                .filter(item -> CollectionUtils.isEmpty(item.getResult()))
                .collect(Collectors.toList());

        // 从接口中查询未缓存的数据
        if (!nonCacheConfigMap.isEmpty()) {
            try {
                GetEnterpriseConfigListByConfigTypeReqDto reqDto = new GetEnterpriseConfigListByConfigTypeReqDto();
                reqDto.setEnterpriseId(enterpriseId);

                List<EnterpriseGlobalConfigType> configTypeList = nonCacheConfigMap.stream()
                        .map(item -> new EnterpriseGlobalConfigType(item.getConfigType().getValue(), ProductEnum.NONE.getValue()))
                        .collect(Collectors.toList());

                reqDto.setConfigTypeList(configTypeList);


                GetEnterpriseConfigListByConfigTypeResDto response = enterpriseConfigApiService.getEnterpriseConfigListByConfigType(reqDto);
                List<EnterpriseGlobalConfigTypeInfo> allResult = response != null && response.getConfigTypeList() != null
                        ? response.getConfigTypeList()
                        : new ArrayList<>();

                for (EnterpriseGlobalConfigMap item : nonCacheConfigMap) {
                    List<EnterpriseGlobalConfigTypeInfo> filteredResult = allResult.stream()
                            .filter(c -> c.getConfigType() == item.getConfigType().getValue())
                            .collect(Collectors.toList());
                    item.setResult(filteredResult);
                }
            } catch (Exception e) {
                log.error("从接口查询企业配置失败, enterpriseId: {}", enterpriseId, e);
            }
        }

        // 返回有效配置结果
        return configMap.stream()
                .filter(item -> !CollectionUtils.isEmpty(item.getResult()))
                .flatMap(item -> item.getResult().stream())
                .filter(EnterpriseGlobalConfigTypeInfo::getIsValid)
                .collect(Collectors.toList());
    }

    /**
     * 检查是否开启用户旅行业务初始化行程标准
     */
    public boolean isOpenUserTravelBusinessInitTravelStandard(long memberId) {
        EnterpriseGlobalConfigTypeInfo enterpriseConfig = getMemberSinglelEnterprisesConfigNew(memberId, EnterpriseGlobalConfigEnum.IS_USER_TRAVEL_BUSINESS_INIT_TRAVEL_STANDARD);
        return enterpriseConfig != null && enterpriseConfig.getIsValid();
    }
}

// 辅助类定义
@Setter
@Getter
class EnterpriseGlobalConfigMap {
    // getters and setters
    private EnterpriseGlobalConfigEnum configType;
    private List<EnterpriseGlobalConfigTypeInfo> result;

    public EnterpriseGlobalConfigMap() {}

    public EnterpriseGlobalConfigMap(EnterpriseGlobalConfigEnum configType, List<EnterpriseGlobalConfigTypeInfo> result) {
        this.configType = configType;
        this.result = result;
    }

}
