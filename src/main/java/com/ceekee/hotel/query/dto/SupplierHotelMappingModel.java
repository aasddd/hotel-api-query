package com.ceekee.hotel.query.dto;


import com.ceekee.hotel.query.dto.hotel.SupplierHotelInfoModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 供应商酒店映射模型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierHotelMappingModel {

    /**
     * 供应商类型
     */
    private Integer supplierType;

    /**
     * 供应商ID
     */
    public Long getSupplierHotelId() {
        try {
            return Long.parseLong(supplierHotelCode);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    /**
     * 供应商酒店code 有的是纯数字有的是带子母字符串
     * / 注：锦江酒店给的JHotelId 可能是带有字母的酒店ID，扩展此字段
     */
    private String supplierHotelCode;

    /**
     * 酒店ID
     */
    private long hotelId;

    /**
     * 是否国际
     */
    private boolean isInternational;

    /**
     * 托管企业Id
     */
    private long trustEnterpriseId;

    /**
     * 供应商拓展的酒店Id
     * 备注：住哪儿预付给的是艺龙酒店id
     */
    private String supplierOtherHotelId;

    /**
     * 是否尝试从缓存中获取数据
     */
    private boolean isTryToFetchFromCache = false;

    /**
     * 缓存时间
     */
    private int cacheTime = 5;

    /**
     * 是否价格查询（1.5）
     */
    private boolean isSearchPrice;

    /**
     * 酒店集团名
     */
    private String groupName;

    /**
     * 品牌code
     */
    private int brandCode;

    /**
     * 一次性调用标准化接口，获取房型政策的供应商列表(此功能暂时只支持资源组接口，不支持外包合作方封装的直连api接口)
     */
    private List<SupplierHotelInfoModel> unifiedSuppliers;

    /**
     * 拷贝构造函数 - 深拷贝
     * @param source 源对象
     */
    public SupplierHotelMappingModel(SupplierHotelMappingModel source) {
        if (source != null) {
            this.supplierType = source.supplierType;
            this.supplierHotelCode = source.supplierHotelCode;
            this.hotelId = source.hotelId;
            this.isInternational = source.isInternational;
            this.trustEnterpriseId = source.trustEnterpriseId;
            this.supplierOtherHotelId = source.supplierOtherHotelId;
            this.isTryToFetchFromCache = source.isTryToFetchFromCache;
            this.cacheTime = source.cacheTime;
            this.isSearchPrice = source.isSearchPrice;
            this.groupName = source.groupName;
            this.brandCode = source.brandCode;

            // 深拷贝unifiedSuppliers列表
            if (source.unifiedSuppliers != null) {
                this.unifiedSuppliers = new ArrayList<>();
                for (SupplierHotelInfoModel item : source.unifiedSuppliers) {
                    // 如果SupplierHotelInfoModel也需要深拷贝，请添加相应的拷贝构造函数
                    this.unifiedSuppliers.add(new SupplierHotelInfoModel(item.getSupplierType(), item.getSupplierHotelCode()));
                }
            }
        }
    }
}