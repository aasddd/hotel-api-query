package com.ceekee.hotel.query.dto;

import com.ceekee.hotel.query.enums.QueryHotelPriceSceneEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 获取房间列表请求DTO
 * 对应C#的GetRoomListReqDto类
 * 注意：使用JsonProperty保持与.NET的序列化兼容性
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GetRoomListReqDto extends BaseRequestDto {

    /**
     * 酒店Id
     */
    @JsonProperty("HotelId")
    private Long hotelId;

    /**
     * 入住时间
     */
    @JsonProperty("ArrivalDate")
    private LocalDateTime arrivalDate;

    /**
     * 离店时间
     */
    @JsonProperty("DepartureDate")
    private LocalDateTime departureDate;

    /**
     * 成人数
     */
    @JsonProperty("NumberOfAdults")
    private Integer numberOfAdults = 1;

    /**
     * 儿童年龄列表
     */
    @JsonProperty("ChildAges")
    private List<Integer> childAges = new ArrayList<>();

    /**
     * 是否是差旅订单
     */
    @JsonProperty("IsTravelBussiness")
    private Boolean isTravelBussiness = false;

    /**
     * 只查政策(不查价格)
     */
    @JsonProperty("onlyPolicy")
    private Boolean onlyPolicy = false;

    /**
     * 是否是推送分销商价格时的查价
     */
    @JsonProperty("distributionPush")
    private Boolean distributionPush = false;

    /**
     * 分销酒店模型
     */
    @JsonProperty("distributionHotel")
    private DistributionHotelModel distributionHotel;

    /**
     * 搜索轨迹
     */
    @JsonProperty("SearchTrack")
    private SearchTrackDto searchTrack;

    /**
     * 提交订单金额
     */
    @JsonProperty("SubmitOrderAmount")
    private Integer submitOrderAmount;

    /**
     * 查询指定供应商资源
     */
    @JsonProperty("SpecifiedSupplierTypes")
    private List<Integer> specifiedSupplierTypes;

    /**
     * 手机号
     */
    @JsonProperty("PhoneNumber")
    private String phoneNumber;

    /**
     * 查询本接口是否是为了获取最小价
     * 注：资源组调用接口获取最小价时，不用查真实会员价。美团接口的qps会被占用，接口被封
     */
    @JsonProperty("IsAimToGetLowestPrice")
    private Boolean isAimToGetLowestPrice = false;

    /**
     * 纬度 [-90, 90]
     */
    @JsonProperty("Lat")
    private Double lat;

    /**
     * 经度 [-180, 180]
     */
    @JsonProperty("Lon")
    private Double lon;

    /**
     * 是否查询本地落库价格
     */
    @JsonProperty("IsLocalDBPriceAvailable")
    private Boolean isLocalDBPriceAvailable = true;

    /**
     * 华住 是否走落地 （TODO：全部开放后移除）
     */
    @JsonProperty("IsHuazhuSearchLocal")
    private Boolean isHuazhuSearchLocal = false;

    /**
     * 是否使用供应商会员表号码池
     * 注：号码池就是由思客提供的手机号注册了供应商会员。 在查价时，可以使用这些手机号查询会员价以获取最优有时的价格
     */
    @JsonProperty("IsUseSupplierMemberPool")
    private Boolean isUseSupplierMemberPool;

    /**
     * 是否创单job查价
     */
    @JsonProperty("IsFromCreateJob")
    private Boolean isFromCreateJob = false;

    /**
     * 政策id生成器版本号
     */
    @JsonProperty("PolicyIdGeneratorVerson")
    private Integer policyIdGeneratorVerson;

    /**
     * 来自号码池的手机号
     */
    @JsonProperty("PhoneNumberOfFromPool")
    private String phoneNumberOfFromPool;

    /**
     * 号码池号码对应的供应商
     */
    @JsonProperty("PhoneNumberOfFromPoolSupplierType")
    private Integer phoneNumberOfFromPoolSupplierType;

    /**
     * 筛选条件
     */
    @JsonProperty("FilterList")
    private List<String> filterList;

    /**
     * 入住信息筛选集合
     */
    @JsonProperty("CheckInRoomList")
    private List<CheckInRoomInfo> checkInRoomList;

    /**
     * 创建供应商单是否走最低卡逻辑
     */
    @JsonProperty("IsGoLowerTrust")
    private Boolean isGoLowerTrust = false;

    /**
     * 差标
     */
    @JsonProperty("StandardAmount")
    private BigDecimal standardAmount;

    /**
     * 是否统一代订人
     */
    @JsonProperty("IsPrivilegeStaffs")
    private Boolean isPrivilegeStaffs;

    /**
     * 是否是可订时的查价
     */
    @JsonProperty("IsBookCheck")
    private Boolean isBookCheck;

    /**
     * 推荐规则id
     */
    @JsonProperty("RecommendRuleId")
    private Long recommendRuleId;

    /**
     * 应用场景值
     */
    @JsonProperty("ScenarioValue")
    private String scenarioValue;

    /**
     * 是否只查托管的mapping
     */
    @JsonProperty("IsOnlyMappingTrustSupplier")
    private Boolean isOnlyMappingTrustSupplier = false;

    /**
     * 只查托管mapping的供应商
     */
    @JsonProperty("OnlyMappingTrustSupplier")
    private Integer onlyMappingTrustSupplier;

    /**
     * 是否azgo失败重试
     */
    @JsonProperty("IsAzgoFailedRetry")
    private Boolean isAzgoFailedRetry = false;

    /**
     * 是否创建即时确认订单
     */
    @JsonProperty("CreateInstantConfimOrder")
    private Boolean createInstantConfimOrder = false;

    /**
     * 查价场景
     */
    @JsonProperty("Scene")
    private Integer scene = QueryHotelPriceSceneEnum.Default.getCode();
}
