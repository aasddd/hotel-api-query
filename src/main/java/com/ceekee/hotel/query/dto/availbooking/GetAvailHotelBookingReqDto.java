package com.ceekee.hotel.query.dto.availbooking;


import com.ceekee.hotel.query.dto.BaseRequestDto;
import com.ceekee.hotel.query.dto.DistributionHotelModel;
import com.ceekee.hotel.query.dto.room.PolicyMappingInfoModel;
import com.ceekee.hotel.query.dto.room.PriceDaily;
import com.ceekee.hotel.query.dto.room.ResidentInfoModel;
import com.ceekee.hotel.query.dto.room.UsedCouponInfo;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 可定检查请求体
 * 继承自 BaseRequestDto
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetAvailHotelBookingReqDto extends BaseRequestDto {

    /**
     * 酒店Id
     */
    @NotNull(message = "酒店ID不能为空")
    @Min(value = 1, message = "酒店ID必须大于0")
    private Long hotelId;

    /**
     * 房型政策
     */
    @NotBlank(message = "政策ID不能为空")
    private String policyId;

    /**
     * 入住日期
     */
    @NotNull(message = "入住日期不能为空")
    private LocalDateTime checkInDate;

    /**
     * 离店日期
     */
    @NotNull(message = "离店日期不能为空")
    private LocalDateTime checkOutDate;

    /**
     * 房间数
     */
    @Min(value = 1, message = "房间数必须大于0")
    private Integer quantity;

    /**
     * 最晚到店时间
     */
    private LocalDateTime lastArrivalTime;

    /**
     * 供应商
     */
    private SupplierTypeEnum supplierType;

    /**
     * 单间 成人数
     */
    @Builder.Default
    private Integer numberOfAdults = 2;

    /**
     * 单间 儿童年龄列表
     */
    @Builder.Default
    private List<Integer> childAges = new ArrayList<>();

    /**
     * 使用的优惠券列表
     */
    @Builder.Default
    private List<UsedCouponInfo> usedCoupons = new ArrayList<>();

    /**
     * 分销酒店信息
     */
    private DistributionHotelModel distributionHotel;

    /**
     * 预订人手机号
     */
    private String phoneNumber;

    /**
     * 订单总成本
     */
    private Integer orderTotalCost;

    /**
     * 是否job下单
     */
    @Builder.Default
    private Boolean isFromSubmitReplace = false;

    /**
     * 创建供应商订单的优势结算价的政策，按照CeeKeeCostPrice生效排序的
     */
    private List<PolicyMappingInfoModel> roomPolicies;

    /**
     * 是否会员价政策
     */
    private Boolean isMemberPrice;

    /**
     * 是否是差旅订单
     */
    private Boolean isTravelBussiness;

    // ========== 国际酒店接入新增字段 ==========

    /**
     * 客户选择的偏好床型id
     */
    private String bedGroupId;

    /**
     * 入住人列表--按人
     */
    private List<ResidentInfoModel> residentInfos;

    // ========== 其他字段 ==========

    /**
     * 差标
     */
    private BigDecimal standardAmount;

    /**
     * 是否统一代订人
     */
    private Boolean isPrivilegeStaffs;

    /**
     * 是否是下单可定
     */
    @Builder.Default
    private Boolean isFromSubmitAvail = false;

    /**
     * 分销推送或者查落地模式
     */
    @Builder.Default
    private Boolean distributionPush = false;

    /**
     * 是否是可定检查
     */
    @Builder.Default
    private Boolean isBookCheck = true;

    /**
     * 记录获取单政策的长政策id，用于排查问题
     */
    private String curLongPolicyId;

    /**
     * 记录获取单政策的短政策id，用于排查问题
     */
    private String curPolicyId;

    /**
     * 卖价(均价)
     */
    private Integer salesPrice;

    /**
     * 价格日历
     */
    @Builder.Default
    private List<PriceDaily> priceDailys = new ArrayList<>();

    /**
     * 获取供应商政策id（与policyId相同）
     */
    public String getSupplierPolicyId() {
        return this.policyId;
    }
}