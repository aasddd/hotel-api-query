package com.ceekee.hotel.query.dto.room;


import com.ceekee.hotel.query.dto.GeoModel;
import com.ceekee.hotel.query.enums.PlatEnum;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 获取供应商房型列表请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetSupplierRoomListReqDto {

    /**
     * 入住时间
     */
    private LocalDateTime checkInDate;

    /**
     * 离店时间
     */
    private LocalDateTime checkOutDate;

    /**
     * 房型Code
     */
    private String roomTypeCode;

    /**
     * 房型Id
     */
    private String roomId;

    /**
     * 房间数量
     */
    @Builder.Default
    private Integer roomNum = 1;

    /**
     * 成人数
     */
    @Builder.Default
    private Integer numberOfAdults = 2;

    /**
     * 儿童数
     */
    private List<Integer> childAges;

    /**
     * 会员ID
     */
    @Builder.Default
    private String memberId = "";

    /**
     * 已解密会员ID
     */
    private Long decryptedMemberId;

    /**
     * 企业id（后端逻辑中赋值）
     */
    private Long enterpriseId;

    /**
     * 平台id
     */
    private Integer platEnum;

    /**
     * 渠道id
     */
    private Integer refId;

    /**
     * 版本号
     */
    private String version;

    /**
     * 供应商会员信息
     */
    private SupplierMemberInfoModel supplierMemberInfo;

    /**
     * 携程推荐等级
     */
    private Double ctripRecommendLevel;

    /**
     * 酒店星级，携程查价使用(根据酒店星级判断结算价的折扣)
     */
    private Integer starRating;

    /**
     * 是否走会员价接口
     */
    private Boolean isMemberPriceApi;

    /**
     * 供应商托管信息
     */
    private SupplierTrustInfoModel supplierTrustInfo;

    /**
     * 供应商分销信息
     */
    private SupplierDistributionInfo supplierDistributionInfo;

    /**
     * 城市code
     */
    private Long cityCode;

    /**
     * 城市名称
     */
    private String cityName;

    /**
     * 酒店坐标
     */
    private GeoModel geo;

    /**
     * 是否可以使用携程优惠券
     */
    private Boolean isCtripCouponUseable;

    /**
     * 是否是差旅订单
     */
    private Boolean isTravelBussiness;

    /**
     * 计算额外赠送的积分数比例（携程优惠券）
     */
    private BigDecimal extraBonusPointsRate;

    /**
     * 是否直连供应商
     */
    @Builder.Default
    private Boolean isDirectSupplier = true;

    /**
     * 纬度 [-90, 90]
     */
    private Double lat;

    /**
     * 经度 [-180, 180]
     */
    private Double lon;

    /**
     * 客户端请求的IP
     */
    private String clientIp;

    /**
     * 是否查询本地落库价格
     */
    @Builder.Default
    private Boolean isLocalDBPriceAvailable = true;

    /**
     * 华住 是否走落地 （TODO：全部开放后移除）
     */
    @Builder.Default
    private Boolean isHuazhuSearchLocal = false;

    /**
     * 政策id生成器版本号
     */
    private Integer policyIdGeneratorVerson;

    /**
     * 接口超时时间(单元：秒)
     */
    private BigDecimal timeOutOfSeconds;

    /**
     * 是否创单job查价
     */
    @Builder.Default
    private Boolean isFromCreateJob = false;

    /**
     * 只查政策(不查价格)
     */
    @Builder.Default
    private Boolean onlyPolicy = false;

    /**
     * 是否是推送分销商价格时的查价
     */
    @Builder.Default
    private Boolean distributionPush = false;

    /**
     * 是否有票政策
     */
    @Builder.Default
    private Boolean isHaveInvoice = true;

    /**
     * 付迅、美团特殊情况的自营价格处理，参考定价的逻辑的判断
     */
    @Builder.Default
    private Boolean isDistributionNotCeekeePrice = false;

    /**
     * 是否可定,赋值true时查价不走落地走直连
     */
    private Boolean isBookCheck;

    /**
     * 是否分销
     */
    private Boolean isDistribution;

    /**
     * 是否东呈呈企通
     */
    @Builder.Default
    private Boolean isDossenPlat = false;

    /**
     * 查询落地价格未返回数据时，根据该字段判断是否需要再查一直直连价格
     */
    private Boolean searchPriceAgain;

    /**
     * 所有时间内只走落地
     */
    private Boolean allTimeOnlyLocal;

    /**
     * 针对所有时间内只走落地的排除携程
     */
    private Boolean excludeCtripForAllTimeOnlyLocal;

    private Boolean localNoData;

    /**
     * 是否是参考库存的查价
     */
    private Boolean isForReferToStock;

    /**
     * 酒店等级
     */
    private String hotelGrade;
    /**
     * 渠道id
     */
    private Integer agentPlatId;


    public GetSupplierRoomListReqDto deepCopy() {
        GetSupplierRoomListReqDto copy = new GetSupplierRoomListReqDto();

        copy.checkInDate = this.checkInDate != null ? LocalDateTime.from(this.checkInDate) : null;
        copy.checkOutDate = this.checkOutDate != null ? LocalDateTime.from(this.checkOutDate) : null;
        copy.roomTypeCode = this.roomTypeCode;
        copy.roomId = this.roomId;
        copy.roomNum = this.roomNum;
        copy.numberOfAdults = this.numberOfAdults;
        copy.childAges = this.childAges != null ? new ArrayList<>(this.childAges) : null;
        copy.memberId = this.memberId;
        copy.decryptedMemberId = this.decryptedMemberId;
        copy.enterpriseId = this.enterpriseId;
        copy.platEnum = this.platEnum; // 如果 PlatEnum 是枚举，直接赋值即可（枚举是不可变的）
        copy.refId = this.refId;
        copy.version = this.version;

        copy.supplierMemberInfo = this.supplierMemberInfo != null ? this.supplierMemberInfo.deepCopy() : null;
        copy.ctripRecommendLevel = this.ctripRecommendLevel;
        copy.starRating = this.starRating;
        copy.isMemberPriceApi = this.isMemberPriceApi;
        copy.supplierTrustInfo = this.supplierTrustInfo != null ? this.supplierTrustInfo.deepCopy() : null;
        copy.supplierDistributionInfo = this.supplierDistributionInfo != null ? this.supplierDistributionInfo.deepCopy() : null;

        copy.cityCode = this.cityCode;
        copy.cityName = this.cityName;
        copy.geo = this.geo != null ? this.geo.deepCopy() : null;
        copy.isCtripCouponUseable = this.isCtripCouponUseable;
        copy.isTravelBussiness = this.isTravelBussiness;
        copy.extraBonusPointsRate = this.extraBonusPointsRate != null ? new BigDecimal(this.extraBonusPointsRate.toString()) : null;
        copy.isDirectSupplier = this.isDirectSupplier;
        copy.lat = this.lat;
        copy.lon = this.lon;
        copy.clientIp = this.clientIp;
        copy.isLocalDBPriceAvailable = this.isLocalDBPriceAvailable;
        copy.isHuazhuSearchLocal = this.isHuazhuSearchLocal;
        copy.policyIdGeneratorVerson = this.policyIdGeneratorVerson;
        copy.timeOutOfSeconds = this.timeOutOfSeconds != null ? new BigDecimal(this.timeOutOfSeconds.toString()) : null;
        copy.isFromCreateJob = this.isFromCreateJob;
        copy.onlyPolicy = this.onlyPolicy;
        copy.distributionPush = this.distributionPush;
        copy.isHaveInvoice = this.isHaveInvoice;
        copy.isDistributionNotCeekeePrice = this.isDistributionNotCeekeePrice;
        copy.isBookCheck = this.isBookCheck;
        copy.isDistribution = this.isDistribution;
        copy.isDossenPlat = this.isDossenPlat;
        copy.searchPriceAgain = this.searchPriceAgain;
        copy.allTimeOnlyLocal = this.allTimeOnlyLocal;
        copy.excludeCtripForAllTimeOnlyLocal = this.excludeCtripForAllTimeOnlyLocal;
        copy.localNoData = this.localNoData;
        copy.isForReferToStock = this.isForReferToStock;
        copy.hotelGrade = this.hotelGrade;
        copy.agentPlatId = this.agentPlatId;

        return copy;
    }

}