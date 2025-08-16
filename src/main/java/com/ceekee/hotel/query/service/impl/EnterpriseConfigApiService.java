package com.ceekee.hotel.query.service.impl;

import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.dto.GetCustomerResDto;
import com.ceekee.hotel.query.dto.enterprise.EnterpriseGlobalConfigModel;
import com.ceekee.hotel.query.dto.enterprise.GetEnterpriseConfigListByConfigTypeReqDto;
import com.ceekee.hotel.query.dto.enterprise.GetEnterpriseConfigListByConfigTypeResDto;
import com.ceekee.hotel.query.dto.enterprise.SearchEnterpriseGlobalConfigReqDto;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigReqDto;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigResDto;
import com.ceekee.hotel.query.enums.ResponseCodeEnum;
import com.ceekee.hotel.query.exceptions.BusinessException;
import com.ceekee.hotel.query.feign.CommonBusinessApiClient;
import com.ceekee.hotel.query.feign.model.ApiResponse;
import com.ceekee.hotel.query.service.IEnterpriseConfigApiService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 企业信息配置信息
 */
@Slf4j
@Service
public class EnterpriseConfigApiService implements IEnterpriseConfigApiService {

    @Autowired
    private CommonBusinessApiClient commonBusinessApiClient;
    @Autowired
    private ICacheService cacheService;
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 查询企业全局配置
     *
     * @param memberId     会员ID，默认为0
     * @param enterpriseId 企业ID，默认为0
     * @return 企业全局配置列表
     */
    @Override
    public List<EnterpriseGlobalConfigModel> getAllGlobalConfigs(long memberId, long enterpriseId) throws JsonProcessingException {
        if (enterpriseId > 0) {
            String cacheKey = "EnterpriseAllGlobalConfigs:" + enterpriseId;
            String cachedData = cacheService.get(cacheKey);
            if (StringUtils.hasText(cachedData)) {
                return objectMapper.readValue(cachedData, new TypeReference<>() {
                });
            }
        }

        SearchEnterpriseGlobalConfigReqDto request = SearchEnterpriseGlobalConfigReqDto.builder()
                .enterpriseId(enterpriseId)
                .decryptedMemberId(memberId)
                .memberId(String.valueOf(memberId))
                .build();

        try {
            // 添加Header参数 - Source
            String systemId = System.getProperty("systemId", "default");
            // 这里假设你有类似的Header处理机制

            ApiResponse<List<EnterpriseGlobalConfigModel>> response =
                    commonBusinessApiClient.getAllGlobalConfigsAsync(request);

            // 检查BaseCode
            if (ResponseCodeEnum.RESP_CODE_0000.getCode().equals(response.getBaseCode())) {
                // 检查Code是否以0000结尾
                if (!response.getCode().endsWith(ResponseCodeEnum.RESP_CODE_0000.toString())) {
                    ResponseCodeEnum code = ResponseCodeEnum.getByCode(response.getCode());
                    throw new BusinessException(code, response.getMsg());
                }
                return response.getData();
            } else {
                // 发送钉钉/企业微信错误消息
//                DingdingMsgHelper.sendWechatErrorMsgAsync("调用外部接口-系统异常",
//                        String.format("Service：%s \n Method: %s \n %s",
//                                "EnterpriseConfigApiService", "getAllGlobalConfigs", response.getBaseMsg()));
                throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, response.getBaseMsg());
            }
        } catch (BusinessException e) {
            // 重新抛出业务异常
            throw e;
        } catch (Exception e) {
            log.error("调用获取企业全局配置接口异常", e);
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "调用获取企业全局配置接口异常: " + e.getMessage());
        }
    }

    /**
     * 根据企业id和业务线类型查询企业价格配置信息
     *
     * @param req 查询请求参数
     * @return 企业价格配置响应信息
     */
    @Override
    public GetEnterprisePriceConfigResDto getEnterprisePriceConfig(GetEnterprisePriceConfigReqDto req) {
        try {
            ApiResponse<GetEnterprisePriceConfigResDto> response =
                    commonBusinessApiClient.getEnterprisePriceConfig(req);

            // 检查BaseCode
            if (ResponseCodeEnum.RESP_CODE_0000.getCode().equals(response.getBaseCode())) {
                // 检查Code是否以0000结尾
                if (!response.getCode().endsWith(ResponseCodeEnum.RESP_CODE_0000.toString())) {
                    ResponseCodeEnum code = ResponseCodeEnum.getByCode(response.getCode());
                    throw new BusinessException(code, response.getMsg());
                }
                return response.getData();
            } else {
                // 发送钉钉/企业微信错误消息
//                DingdingMsgHelper.sendWechatErrorMsgAsync("调用外部接口-系统异常",
//                        String.format("Service：%s \n Method: %s \n %s",
//                                "EnterpriseConfigApiService", "getEnterprisePriceConfig", response.getBaseMsg()));
                throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, response.getBaseMsg());
            }
        } catch (BusinessException e) {
            // 重新抛出业务异常
            throw e;
        } catch (Exception e) {
            log.error("调用获取企业价格配置接口异常", e);
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "调用获取企业价格配置接口异常: " + e.getMessage());
        }
    }

    /**
     * 根据配置类型查询企业配置列表
     * @param req 查询请求参数
     * @return
     */
    @Override
    public GetEnterpriseConfigListByConfigTypeResDto getEnterpriseConfigListByConfigType(GetEnterpriseConfigListByConfigTypeReqDto req) {
        try {
            ApiResponse<GetEnterpriseConfigListByConfigTypeResDto> response =
                    commonBusinessApiClient.getEnterpriseConfigListByConfigType(req);

            // 检查BaseCode
            if (ResponseCodeEnum.RESP_CODE_0000.getCode().equals(response.getBaseCode())) {
                // 检查Code是否以0000结尾
                if (!response.getCode().endsWith(ResponseCodeEnum.RESP_CODE_0000.toString())) {
                    ResponseCodeEnum code = ResponseCodeEnum.getByCode(response.getCode());
                    throw new BusinessException(code, response.getMsg());
                }
                return response.getData();
            } else {
                // 发送钉钉/企业微信错误消息
//                DingdingMsgHelper.sendWechatErrorMsgAsync("调用外部接口-系统异常",
//                        String.format("Service：%s \n Method: %s \n %s",
//                                "EnterpriseConfigApiService", "getEnterprisePriceConfig", response.getBaseMsg()));
                throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, response.getBaseMsg());
            }
        } catch (BusinessException e) {
            // 重新抛出业务异常
            throw e;
        } catch (Exception e) {
            log.error("根据配置类型查询企业配置列表", e);
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "根据配置类型查询企业配置列表: " + e.getMessage());
        }
    }
}