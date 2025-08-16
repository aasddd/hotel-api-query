package com.ceekee.hotel.query.service.impl;


import com.ceekee.hotel.query.dto.BusinessRepresentativeResDto;
import com.ceekee.hotel.query.dto.PublicConfigureModel;
import com.ceekee.hotel.query.service.IPublicConfigureApiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公共配置信息
 */
@Slf4j
@Service
public class PublicConfigureApiService implements IPublicConfigureApiService {

    @Override
    public PublicConfigureModel getConfigByKey(String key) {
        // 实现根据key获取配置实体的逻辑
        // 这里应该调用实际的API或数据库查询
        PublicConfigureModel model = new PublicConfigureModel();
        model.setKey(key);
        // 设置其他属性...
        return model;
    }

    @Override
    public String getConfigValueByKey(String key) {
        // 实现根据key获取配置value的逻辑
        try {
            // 这里应该调用实际的API或数据库查询
            PublicConfigureModel config = getConfigByKey(key);
            return config != null ? config.getValue() : "";
        } catch (Exception ex) {
            log.error("GetConfigValueByKey从配置中获取信息发生异常，" + ex.getMessage(),ex);
            return "";
        }
    }

    @Override
    public BusinessRepresentativeResDto getBusinessRepresentativeInfo() {
        // 实现获取业务代表信息的逻辑
        try {
            String value = getConfigValueByKey("BusinessRepresentative");
            if (value != null && !value.trim().isEmpty()) {
                // 这里应该将value转换为BusinessRepresentativeResDto对象
                return new BusinessRepresentativeResDto();
            }
        } catch (Exception ex) {
            log.error("获取业务代表信息从配置中获取业务代表信息发生异常，" + ex.getMessage(),ex);
        }

        BusinessRepresentativeResDto defaultDto = new BusinessRepresentativeResDto();
        defaultDto.setId(97L);
        defaultDto.setName("周艳");
        defaultDto.setEmail("service@ceekee.com");
        defaultDto.setMobileCountryCode(86);
        defaultDto.setMobileNumber("13862425397");
        return defaultDto;
    }

    @Override
    public List<PublicConfigureModel> getConfigByParentKey(String parentKey) {
        // 实现根据父key获取配置列表的逻辑
        // 这里应该调用实际的API或数据库查询
        // 模拟实现
        return List.of();
    }

    @Override
    public BusinessRepresentativeResDto getBusinessRepresentativeInfoForForHotel() {
        // 实现获取酒店业务代表信息的逻辑
        try {
            String value = getConfigValueByKey("BusinessRepresentativeForHotel");
            if (value != null && !value.trim().isEmpty()) {
                // 这里应该将value转换为BusinessRepresentativeResDto对象
                return new BusinessRepresentativeResDto();
            }
        } catch (Exception ex) {
            log.error("获取业务代表信息从配置中获取业务代表信息发生异常，" + ex.getMessage(),ex);
        }

        BusinessRepresentativeResDto defaultDto = new BusinessRepresentativeResDto();
        defaultDto.setId(97L);
        defaultDto.setName("值班经理");
        defaultDto.setEmail("shanglv@ceekee.com");
        defaultDto.setMobileCountryCode(86);
        defaultDto.setMobileNumber("18100677362");
        return defaultDto;
    }
}