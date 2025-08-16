package com.ceekee.hotel.query.service;


import com.ceekee.hotel.query.dto.BusinessRepresentativeResDto;
import com.ceekee.hotel.query.dto.PublicConfigureModel;

import java.util.List;

/**
 * 公共配置API服务接口
 */
public interface IPublicConfigureApiService {

    /**
     * 根据key值查询公共配置信息
     *
     * @param key key值
     * @return 公共配置信息
     */
    PublicConfigureModel getConfigByKey(String key);

    /**
     * 根据key查找value值
     *
     * @param key key值
     * @return value值
     */
    String getConfigValueByKey(String key);

    /**
     * 查询思客业务代表
     *
     * @return 业务代表信息
     */
    BusinessRepresentativeResDto getBusinessRepresentativeInfo();

    /**
     * 根据key值查询公共配置信息
     *
     * @param parentKey 父key值
     * @return 公共配置信息列表
     */
    List<PublicConfigureModel> getConfigByParentKey(String parentKey);

    /**
     * 查询思客业务代表--如家、锦江使用
     *
     * @return 业务代表信息
     */
    BusinessRepresentativeResDto getBusinessRepresentativeInfoForForHotel();
}