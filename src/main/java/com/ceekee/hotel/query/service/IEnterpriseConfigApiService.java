package com.ceekee.hotel.query.service;

import com.ceekee.hotel.query.dto.enterprise.EnterpriseGlobalConfigModel;
import com.ceekee.hotel.query.dto.enterprise.GetEnterpriseConfigListByConfigTypeReqDto;
import com.ceekee.hotel.query.dto.enterprise.GetEnterpriseConfigListByConfigTypeResDto;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigReqDto;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigResDto;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

/**
 * 企业配置服务
 */
public interface IEnterpriseConfigApiService {

    /**
     * 查询企业全局配置
     * @param memberId 会员ID，默认为0
     * @param enterpriseId 企业ID，默认为0
     * @return 企业全局配置列表
     */
    List<EnterpriseGlobalConfigModel> getAllGlobalConfigs(long memberId, long enterpriseId) throws JsonProcessingException;

    /**
     * 根据企业id和业务线类型查询企业价格配置信息
     * @param req 查询请求参数
     * @return 企业价格配置响应信息
     */
    GetEnterprisePriceConfigResDto getEnterprisePriceConfig(GetEnterprisePriceConfigReqDto req);

    /**
     * 根据配置类型查询企业配置列表
     * @param req 查询请求参数
     * @return 企业配置列表响应信息
     */
    GetEnterpriseConfigListByConfigTypeResDto getEnterpriseConfigListByConfigType(GetEnterpriseConfigListByConfigTypeReqDto req);
}