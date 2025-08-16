package com.ceekee.hotel.query.dto.room;

import com.ceekee.hotel.query.enums.PolicyUsageEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 房型政策信息
 */
@Data
@NoArgsConstructor
public class RoomTypePolicyInfo {
    /**
     * 政策描述信息
     */
    @JsonProperty("RuleInfos")
    private List<RuleInfo> ruleInfos;

    /**
     * 同程艺龙酒店SessionId
     */
    @JsonProperty("TcElongSessionId")
    private String tcElongSessionId;

    /**
     * 携程 国际酒店专用
     * 可定检查流水号。若价格查询接口返回该参数，则将该参数传入可定检查的请求中。
     */
    @JsonProperty("BookingCode")
    private String bookingCode;

    /**
     * 携程 国际酒店专用
     * 价格计划ID。若价格查询接口返回该参数，则将该参数传入可定检查的请求中。
     */
    @JsonProperty("RateplanID")
    private String rateplanId;

    /**
     * 解决合并房型后获取不到同程房型Id,用于飞猪分销
     */
    @JsonProperty("RoomId")
    private String roomId;

    @JsonProperty("RoomName")
    private String roomName;

    @JsonProperty("PolicyId")
    private String policyId;

    /**
     * 短政策id(md5加密后端的16位长度)
     */
    @JsonProperty("LongPolicyId")
    private String longPolicyId;

    /**
     * 政策名称(早餐+床型 eg:无早(双床))
     */
    @JsonProperty("PolicyName")
    private String policyName;

    /**
     * 普票/专票(统一处理)
     */
    @JsonProperty("TicketType")
    private String ticketType = "";

    /**
     * 取消规则枚举
     */
    @JsonProperty("CancelRule")
    private Integer cancelRule;

    /**
     * 原始取消规则枚举
     */
    @JsonProperty("OrgCancelRule")
    private Integer orgCancelRule;

    /**
     * 原始取消规则详细描述
     */
    @JsonProperty("OrgCancelRulePolicyDec")
    private String orgCancelRulePolicyDec;

    /**
     * 最晚取消时间
     */
    @JsonProperty("OrgLastCancelTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orgLastCancelTime = LocalDateTime.of(1900, 1, 1, 0, 0, 0);

    /**
     * 取消罚款-住哪、丽呈
     */
    @JsonProperty("CancelAmount")
    private BigDecimal cancelAmount;

    /**
     * 取消规则枚举描述
     */
    @JsonProperty("CancelRuleDec")
    private String cancelRuleDec;

    /**
     * 取消规则详细描述
     */
    @JsonProperty("CancelRulePolicyDec")
    private String cancelRulePolicyDec;

    /**
     * 最晚取消时间
     */
    @JsonProperty("LastCancelTime")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastCancelTime;

    /**
     * 是否立即确认
     */
    @JsonProperty("IsInstantConfirmation")
    private boolean isInstantConfirmation;

    /**
     * 即时确认文案
     */
    @JsonProperty("InstantConfirmationDec")
    private String instantConfirmationDec;

    /**
     * 即时确认详细描述
     */
    @JsonProperty("InstantConfirmationPolicyDec")
    private String instantConfirmationPolicyDec;

    /**
     * 支付类型
     */
    @JsonProperty("PayType")
    private Integer payType;

    /**
     * 支付方式文案(在线付/担保)
     */
    @JsonProperty("PayTypeDec")
    private String payTypeDec;

    /**
     * 支付方式详细描述
     */
    @JsonProperty("PayTypePolicyDec")
    private String payTypePolicyDec;

    /**
     * 销售价(用SetSalesPrice定价，以免每日价格不准)
     * 房型上的最小价卖价后端返回的时候不减去优惠金额，前端自己减，在查价接口里已经返回前优化金额了
     */
    @JsonProperty("SalesPrice")
    private int salesPrice;

    /**
     * 积分抵扣消耗数量
     */
    @JsonProperty("BonusPointsUseAmount")
    private int bonusPointsUseAmount;

    /**
     * 可获得积分值
     */
    @JsonProperty("BonusPointsAmount")
    private int bonusPointsAmount;

    /**
     * 严选获得额外积分值
     */
    @JsonProperty("RecommendExtraBonusPointsAmount")
    private int recommendExtraBonusPointsAmount;

    /**
     * 严选推荐获取额外积分倍数
     */
    @JsonProperty("RecommendBonusPointCalculationRate")
    private BigDecimal recommendBonusPointCalculationRate;

    /**
     * 额外奖励的积分
     */
    @JsonProperty("ExtraBonusPointsAmount")
    private int extraBonusPointsAmount;

    /**
     * 是否被当作新客户（三个月之内签约的算作新客户，反之为老客户）
     */
    @JsonProperty("IsAsNewEnterprise")
    private boolean isAsNewEnterprise;

    /**
     * 结算价，用于加价计算，可能会有小数点误差
     */
    @JsonProperty("SettlePrice")
    private BigDecimal settlePrice;

    /**
     * 代理商结算价
     */
    @JsonProperty("AgentSettlePrice")
    private BigDecimal agentSettlePrice;

    /**
     * 该酒店最小价，用于计算未超标浪费金额
     */
    @JsonProperty("MinPrice")
    private int minPrice;

    /**
     * 剩余房间数
     */
    @JsonProperty("RemainingRoomCount")
    private int remainingRoomCount;

    /**
     * 供应商
     */
    @JsonProperty("SupplierType")
    private Integer supplierType;

    /**
     * 预订限制标签
     */
    @JsonProperty("PolicyTags")
    private List<String> policyTags = new ArrayList<>();

    /**
     * 最小间数限制
     */
    @JsonProperty("MinAmount")
    private int minAmount = 1;

    /**
     * 最大间数限制
     */
    @JsonProperty("MaxAmount")
    private int maxAmount = 10;

    /**
     * 房间最大入住人数
     */
    @JsonProperty("Person")
    private int person;

    /**
     * 房间最大入住成人数
     */
    @JsonProperty("Adult")
    private int adult;

    /**
     * 房间最大入住儿童数
     */
    @JsonProperty("Children")
    private int children;

    /**
     * 房间可住儿童年龄
     */
    @JsonProperty("ChildAge")
    private int childAge;

    /**
     * 房间可住儿童年龄 -创建供应商订单时使用
     */
    @JsonProperty("ChildAges")
    private String childAges;

    /**
     * 是否有窗枚举
     */
    @JsonProperty("HasWindowEnum")
    private Integer hasWindowEnum;

    /**
     * 早餐枚举
     */
    @JsonProperty("Breakfastr")
    private Integer breakfast;

    /**
     * 床型
     */
    @JsonProperty("BedType")
    private String bedType = "";

    /**
     * 红包优惠券描述
     */
    @JsonProperty("CouponServiceDesc")
    private String couponServiceDesc;

    /**
     * 1间多晚总价(供应商原始结算价格)
     */
    @JsonProperty("SupplierSettlementNightsPrice")
    private BigDecimal supplierSettlementNightsPrice;

    /**
     * 价格日历
     */
    @JsonProperty("PriceDailys")
    private List<PriceDaily> priceDailys = new ArrayList<>();

    /**
     * 取消规则
     */
    @JsonProperty("CancelPolicyInfos")
    private List<CancelPolicyInfo> cancelPolicyInfos;

    /**
     * 预定规则
     */
    @JsonProperty("BookRule")
    private HotelBookRuleInfo bookRule;

    /**
     * 是否可定,前端优先用RemainingRoomCount判断是否售罄，此字段主要对于造的政策是否可以被预订
     */
    @JsonProperty("IsCanBookable")
    private boolean isCanBookable = true;

    /**
     * (合并房型政策使用)
     */
    @JsonProperty("SpecialTags")
    private String specialTags = "";

    /**
     * 价格政策信息【深捷旅】
     */
    @JsonProperty("OrderParams")
    private String orderParams = "";

    /**
     * 供应商房型政策
     */
    @JsonProperty("SupplierResponse")
    private Object supplierResponse;

    /**
     * 床数量
     */
    @JsonProperty("NumberOfBeds")
    private int numberOfBeds;

    /**
     * 发票类型
     */
    @JsonProperty("InvoiceType")
    private Integer invoiceType;

    /**
     * 供应商发票类型
     */
    @JsonProperty("SupplierInvoiceType")
    private Integer supplierInvoiceType;

    /**
     * 供应商会员Id
     */
    @JsonProperty("SupplierMemberId")
    private String supplierMemberId;

    /**
     * 卖价是基于哪个供应商逻辑计算出来的
     */
    @JsonProperty("SalePriceBaseOnDesc")
    private String salePriceBaseOnDesc;

    /**
     * 卖价是基于哪个供应商逻辑计算出来的
     */
    @JsonProperty("SalePriceBaseOnSupplierType")
    private Integer salePriceBaseOnSupplierType;

    /**
     * 是否显示供应商LOGO，有供应商会员价才会显示（true-客户在前端操作登录携程账号 false-后台程序帮客户注册为供应商会员）
     */
    @JsonProperty("IsShowLogo")
    private boolean isShowLogo;

    /**
     * 是否是个人会员价
     */
    @JsonProperty("IsPersonalMemberPrice")
    private boolean isPersonalMemberPrice = false;

    /**
     * Logo来源
     */
    @JsonProperty("LogoFrom")
    private Integer logoFrom;

    /**
     * 是否是真实的托管政策
     * 何为真实托管政策：比如华住酒店，如果企业真实跟华住有合作关系，在思客做了托管，此为真是托管。
     * 如果企业没有跟华住合作，而是使用了差旅管家的账号（卡号）来获取华住价格政策，此政策标识为假的托管政策
     */
    @JsonProperty("IsRealHostedPrice")
    private boolean isRealHostedPrice;

    /**
     * 是否显示特殊价格
     */
    @JsonProperty("IsShowSpecialPrice")
    private int isShowSpecialPrice;

    /**
     * 钉钉市场试用账号资源优惠金额
     */
    @JsonProperty("DiscountsPrice")
    private int discountsPrice = 0;

    /**
     * 是否可用华住优惠券
     */
    @JsonProperty("IsCanUseSupplierCoupon")
    private boolean isCanUseSupplierCoupon;

    /**
     * 是否走会员价接口
     */
    @JsonProperty("IsMemberPriceApi")
    private boolean isMemberPriceApi;

    /**
     * 底价折扣，用于可订检查计算底价
     */
    @JsonProperty("SettleDiscount")
    private BigDecimal settleDiscount;

    /**
     * 是否推荐房型
     */
    @JsonProperty("IsSelect")
    private boolean isSelect;

    /**
     * 卖价策略价值
     */
    @JsonProperty("PotentialBenefits")
    private int potentialBenefits;

    /**
     * 是否免费退
     */
    @JsonProperty("IsMakeFeelRefund")
    private boolean isMakeFeelRefund;

    /**
     * 收益类型
     */
    @JsonProperty("IncomeType")
    private Integer incomeType;

    /**
     * OTA价格（目前取自携程普通会员价）
     */
    @JsonProperty("OTAPrice")
    private BigDecimal otaPrice;

    /**
     * OTA政策（目前取自携程普通会员价政策）
     */
    @JsonProperty("OTAPolicy")
    private String otaPolicy = "";

    /**
     * 供应商活动
     */
    @JsonProperty("DiscountDetailInfos")
    private List<DiscountDetailInfo> discountDetailInfos = new ArrayList<>();

    @JsonProperty("RateCodeType")
    private String rateCodeType;

    /**
     * 床型+面积 如：大床 23㎡
     */
    @JsonProperty("BedAndAreaDesc")
    private String bedAndAreaDesc;

    /**
     * 有窗 1-4层 可住2人
     */
    @JsonProperty("WindowAndFloorPeoplesDesc")
    private String windowAndFloorPeoplesDesc;

    /**
     * 供应商名称，用于复翼外显
     */
    @JsonProperty("SupplierName")
    private String supplierName = "";

    /**
     * 合并的房型数据(内部使用，不对外输出)
     */
    @JsonProperty("MappingRoomTypes")
    private List<MappingRoomTypeInfo> mappingRoomTypes;

    /**
     * 酒店名称（用于美团分销可定检查）
     */
    @JsonProperty("HotelName")
    private String hotelName = "";

    /**
     * 是否来源于统一标准化接口
     */
    @JsonProperty("IsFromUnifiedApi")
    private boolean isFromUnifiedApi = false;

    /**
     * 是否直连供应商
     */
    @JsonProperty("IsDirectSupplier")
    private boolean isDirectSupplier = true;

    /**
     * 供应商房型政策（暂时用于验证落地的华住85折套卡政策是否有问题）
     */
    @JsonProperty("SupplierRoomPolicyInfo")
    private SupplierRoomPolicyInfoModel supplierRoomPolicyInfo;

    /**
     * 抵用券
     */
    @JsonProperty("CouponCodes")
    private List<String> couponCodes;

    /**
     * 供应商单间夜优惠券平均金额（供应商给的总额，要平均到每晚）
     */
    @JsonProperty("SupplierCouponUnitAmount")
    private BigDecimal supplierCouponUnitAmount;

    /**
     * 政策mappings
     */
    @JsonProperty("PolicyMappings")
    private List<PolicyMappingInfoModel> policyMappings = new ArrayList<>();

    /**
     * 严选推荐赠送优惠券
     */
    @JsonProperty("GiveCoupons")
    private List<GiveCoupon> giveCoupons;

    /**
     * 自营是否针对企业设的价格
     */
    @JsonProperty("IsEnterprisePrice")
    private boolean isEnterprisePrice = false;

    /**
     * 思客精细化底价
     */
    @JsonProperty("CeeKeeCostPrice")
    private BigDecimal ceeKeeCostPrice;

    /**
     * 规则id
     */
    @JsonProperty("CeeKeeCostRuleId")
    private String ceeKeeCostRuleId = "";

    /**
     * 思客精细化计算的卖价
     */
    @JsonProperty("CeekeeSalesPrice")
    private BigDecimal ceekeeSalesPrice;

    /**
     * 规则id
     */
    @JsonProperty("CeeKeeSalesRuleId")
    private Long ceeKeeSalesRuleId;

    /**
     * 价格类型（0，分销价；1，会员价；2，自营；3，协议价,4，美团会员价）
     */
    @JsonProperty("CeeKeeSalesRulePriceType")
    private int ceeKeeSalesRulePriceType = -1;

    /**
     * 加点加价值
     */
    @JsonProperty("CeeKeeSalesRulePriceValue")
    private BigDecimal ceeKeeSalesRulePriceValue;

    /**
     * 是否精细化定价
     */
    @JsonProperty("IsCeeKeeSalesRuleRefined")
    private boolean isCeeKeeSalesRuleRefined;

    /**
     * 用于思客精细化底价计算
     */
    @JsonProperty("CeekeeInvoiceType")
    private Integer ceekeeInvoiceType;

    /**
     * 客户拥有的单店特权(目前只有华住在使用)
     */
    @JsonProperty("HotelSpecialServiceList")
    private List<HotelSpecialServiceInfo> hotelSpecialServiceList;

    /**
     * 酒店单店特权（目前华住在用）
     */
    @JsonProperty("HotelSpecialTags")
    private List<String> hotelSpecialTags = new ArrayList<>();

    /**
     * 是否需要身份证
     */
    @JsonProperty("IsNeedIdentityCard")
    private boolean isNeedIdentityCard;

    /**
     * 证件类型(跟产品线测枚举保持一致)
     */
    @JsonProperty("IdentityCardTypes")
    private List<Integer> identityCardTypes;

    /**
     * (目前只有美团落地用)1、会员价，2、分销价，3、自营价、4、托管价
     * 注：
     * 1、当供应商类型是美团时，UnifiedPriceType=3,4 表示的是思客自营的资源托管在美团那边。这部分资源还是要当做思客自营或者思客托管的资源。
     */
    @JsonProperty("UnifiedPriceType")
    private Integer unifiedPriceType;

    /**
     * 证件类型(跟产品线测枚举保持一致)
     */
    @JsonProperty("NdentityCardType")
    private Integer ndentityCardType;

    /**
     * 是否需要英文名称/汉语拼音
     */
    @JsonProperty("IsNeedEnglishName")
    private boolean isNeedEnglishName = false;

    /**
     * 潜在收益率
     */
    @JsonProperty("PotentialIncome")
    private BigDecimal potentialIncome;

    /**
     * 推荐标签
     */
    @JsonProperty("RecommendTags")
    private List<String> recommendTags;

    /**
     * 结算方式1:底价,2卖价 目前同程直连使用
     */
    @JsonProperty("SettleType")
    private int settleType;

    /**
     * 保险集合
     */
    @JsonProperty("InsureInfos")
    private List<InsureInfo> insureInfos;

    /**
     * 是否屏蔽零毛利(0否1是)
     */
    @JsonProperty("isShieldGross")
    private boolean isShieldGross = false;

    /**
     * 福利，目前是EPS使用
     */
    @JsonProperty("Promotions")
    private List<String> promotions;

    /**
     * 政策下的床型信息，目前eps的一个政策下有多个床型，用户可选择偏好床型
     */
    @JsonProperty("BedGroups")
    private List<BedGroup> bedGroups;

    /**
     * 入住须知
     */
    @JsonProperty("CheckInDesList")
    private List<CheckInDesc> checkInDesList;

    /**
     * 费用信息
     */
    @JsonProperty("FeeInfo")
    private Object feeInfo;

    /**
     * 差标内节省多少钱
     */
    @JsonProperty("SaveMoney")
    private String saveMoney;

    /**
     * 取消描述
     */
    @JsonProperty("CancelDesc")
    private String cancelDesc;

    /**
     * 是否高亮取消描述标签
     */
    @JsonProperty("IsHighlightCancelDescTag")
    private boolean isHighlightCancelDescTag = false;

    /**
     * 品牌code
     */
    @JsonProperty("BrandCode")
    private int brandCode;

    /**
     * 扩展信息
     */
    @JsonProperty("ExtendInfo")
    private String extendInfo;

    /**
     * 推荐位头部标签
     */
    @JsonProperty("RecommendTopTags")
    private String recommendTopTags;

    /**
     * 取消险标签
     */
    @JsonProperty("CancelPolicyTags")
    private String cancelPolicyTags;

    /**
     * 是否只用于定价
     */
    @JsonProperty("IsPricing")
    private boolean isPricing;

    /**
     * 政策使用场景,0正常输出政策，1只用于参考某些供应商的库存,2是否是套华住卡政策,3政策不可售时屏蔽
     */
    @JsonProperty("PolicyUsage")
    private Integer policyUsage = PolicyUsageEnum.NORMAL.getValue();

    /**
     * 是否改动取消规则与确认时长
     */
    @JsonProperty("IsModifyCancelAndConfirm")
    private boolean isModifyCancelAndConfirm = true;

    /**
     * 礼包
     * 使用时需萨成List<GiftModel>
     */
    @JsonProperty("Gifts")
    private String gifts;

    /**
     * 造的优惠金额，不是真减下单金额，只中队展示的时候显示这部分
     */
    @JsonProperty("MakeDiscountsPrice")
    private int makeDiscountsPrice;

    /**
     * 不可订描述，主要用于造政策不可订展示文案
     */
    @JsonProperty("NoBookableText")
    private String noBookableText;

    /**
     * 供应商权益，二进制位表示 (目前仅华住)
     * 华住会权益 1
     */
    @JsonProperty("SupplierSupport")
    private int supplierSupport;

    /**
     * 推荐规则信息
     */
    @JsonProperty("RecommendRuleInfos")
    private List<RecommendRuleInfos> recommendRuleInfos = new ArrayList<>();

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
     * 造免费退的政策对应的原始政策id，用于前端在1.5页面选择非免费退政策时找到免费退政策带到填单页
     */
    @JsonProperty("OrginalPolicyId")
    private String orginalPolicyId;

    /**
     * 特殊政策的描述信息，给前端在UI展示描述数据使用，比如免费退
     */
    @JsonProperty("PolicyProduct")
    private PolicyProduct policyProduct;

    /**
     * 供应商商品标签
     */
    @JsonProperty("GoodsTag")
    private String goodsTag;

    /**
     * 供应商促销标签
     */
    @JsonProperty("Promotion")
    private String promotion;

    /**
     * 节省返现金额
     */
    @JsonProperty("TravelStandardCashBackPrice")
    private BigDecimal travelStandardCashBackPrice;

    /**
     * 节省金额数值
     */
    @JsonProperty("SaveMoneyPrice")
    private BigDecimal saveMoneyPrice;

    /**
     * 企业立减金额
     */
    @JsonProperty("GroupCouponPrice")
    private BigDecimal groupCouponPrice = BigDecimal.ZERO;

    /**
     * 其他优惠券信息
     */
    @JsonProperty("NormalCoupons")
    private List<GiveCoupon> normalCoupons;

    /**
     * 是否SME借卡
     */
    @JsonProperty("IsSMEBorrow")
    private boolean isSMEBorrow;

    /**
     * 思客自营酒店自动同步主要供应商库存房态
     */
    @JsonProperty("AutoSyncRoomStatus")
    private int autoSyncRoomStatus;

    /**
     * 思客自营酒店自动跟价主要供应商
     */
    @JsonProperty("AutoSyncRoomPrice")
    private int autoSyncRoomPrice;

    /**
     * 当前政策是否有即时确认
     */
    @JsonProperty("PolicyHasInstantConfim")
    private boolean policyHasInstantConfim;

    /**
     * 毛利
     */
    @JsonProperty("Profit")
    public BigDecimal getProfit() {
        return BigDecimal.valueOf(salesPrice).subtract(settlePrice != null ? settlePrice : BigDecimal.ZERO);
    }

    /**
     * 复制对象
     */
    public RoomTypePolicyInfo copy() {
        RoomTypePolicyInfo copy = new RoomTypePolicyInfo();
        copy.setRuleInfos(ruleInfos != null ? new ArrayList<>(ruleInfos) : null);
        copy.setTcElongSessionId(tcElongSessionId);
        copy.setBookingCode(bookingCode);
        copy.setRateplanId(rateplanId);
        copy.setRoomId(roomId);
        copy.setRoomName(roomName);
        copy.setPolicyId(policyId);
        copy.setLongPolicyId(longPolicyId);
        copy.setPolicyName(policyName);
        copy.setTicketType(ticketType);
        copy.setCancelRule(cancelRule);
        copy.setOrgCancelRule(orgCancelRule);
        copy.setOrgCancelRulePolicyDec(orgCancelRulePolicyDec);
        copy.setOrgLastCancelTime(orgLastCancelTime);
        copy.setCancelAmount(cancelAmount);
        copy.setCancelRuleDec(cancelRuleDec);
        copy.setCancelRulePolicyDec(cancelRulePolicyDec);
        copy.setLastCancelTime(lastCancelTime);
        copy.setInstantConfirmation(isInstantConfirmation);
        copy.setInstantConfirmationDec(instantConfirmationDec);
        copy.setInstantConfirmationPolicyDec(instantConfirmationPolicyDec);
        copy.setPayType(payType);
        copy.setPayTypeDec(payTypeDec);
        copy.setPayTypePolicyDec(payTypePolicyDec);
        copy.setSalesPrice(salesPrice);
        copy.setBonusPointsUseAmount(bonusPointsUseAmount);
        copy.setBonusPointsAmount(bonusPointsAmount);
        copy.setRecommendExtraBonusPointsAmount(recommendExtraBonusPointsAmount);
        copy.setRecommendBonusPointCalculationRate(recommendBonusPointCalculationRate);
        copy.setExtraBonusPointsAmount(extraBonusPointsAmount);
        copy.setAsNewEnterprise(isAsNewEnterprise);
        copy.setSettlePrice(settlePrice);
        copy.setAgentSettlePrice(agentSettlePrice);
        copy.setMinPrice(minPrice);
        copy.setRemainingRoomCount(remainingRoomCount);
        copy.setSupplierType(supplierType);
        copy.setPolicyTags(policyTags != null ? new ArrayList<>(policyTags) : new ArrayList<>());
        copy.setMinAmount(minAmount);
        copy.setMaxAmount(maxAmount);
        copy.setPerson(person);
        copy.setAdult(adult);
        copy.setChildren(children);
        copy.setChildAge(childAge);
        copy.setChildAges(childAges);
        copy.setHasWindowEnum(hasWindowEnum);
        copy.setBreakfast(breakfast);
        copy.setBedType(bedType);
        copy.setCouponServiceDesc(couponServiceDesc);
        copy.setSupplierSettlementNightsPrice(supplierSettlementNightsPrice);
        copy.setPriceDailys(priceDailys != null ? new ArrayList<>(priceDailys) : new ArrayList<>());
        copy.setCancelPolicyInfos(cancelPolicyInfos != null ? new ArrayList<>(cancelPolicyInfos) : null);
        copy.setBookRule(bookRule);
        copy.setCanBookable(isCanBookable);
        copy.setSpecialTags(specialTags);
        copy.setOrderParams(orderParams);
        copy.setSupplierResponse(supplierResponse);
        copy.setNumberOfBeds(numberOfBeds);
        copy.setInvoiceType(invoiceType);
        copy.setSupplierInvoiceType(supplierInvoiceType);
        copy.setSupplierMemberId(supplierMemberId);
        copy.setSalePriceBaseOnDesc(salePriceBaseOnDesc);
        copy.setSalePriceBaseOnSupplierType(salePriceBaseOnSupplierType);
        copy.setShowLogo(isShowLogo);
        copy.setPersonalMemberPrice(isPersonalMemberPrice);
        copy.setLogoFrom(logoFrom);
        copy.setRealHostedPrice(isRealHostedPrice);
        copy.setIsShowSpecialPrice(isShowSpecialPrice);
        copy.setDiscountsPrice(discountsPrice);
        copy.setCanUseSupplierCoupon(isCanUseSupplierCoupon);
        copy.setMemberPriceApi(isMemberPriceApi);
        copy.setSettleDiscount(settleDiscount);
        copy.setSelect(isSelect);
        copy.setPotentialBenefits(potentialBenefits);
        copy.setMakeFeelRefund(isMakeFeelRefund);
        copy.setIncomeType(incomeType);
        copy.setOtaPrice(otaPrice);
        copy.setOtaPolicy(otaPolicy);
        copy.setDiscountDetailInfos(discountDetailInfos != null ? new ArrayList<>(discountDetailInfos) : new ArrayList<>());
        copy.setRateCodeType(rateCodeType);
        copy.setBedAndAreaDesc(bedAndAreaDesc);
        copy.setWindowAndFloorPeoplesDesc(windowAndFloorPeoplesDesc);
        copy.setSupplierName(supplierName);
        copy.setMappingRoomTypes(mappingRoomTypes != null ? new ArrayList<>(mappingRoomTypes) : null);
        copy.setHotelName(hotelName);
        copy.setFromUnifiedApi(isFromUnifiedApi);
        copy.setDirectSupplier(isDirectSupplier);
        copy.setSupplierRoomPolicyInfo(supplierRoomPolicyInfo);
        copy.setCouponCodes(couponCodes != null ? new ArrayList<>(couponCodes) : null);
        copy.setSupplierCouponUnitAmount(supplierCouponUnitAmount);
        copy.setPolicyMappings(policyMappings != null ? new ArrayList<>(policyMappings) : new ArrayList<>());
        copy.setGiveCoupons(giveCoupons != null ? new ArrayList<>(giveCoupons) : null);
        copy.setEnterprisePrice(isEnterprisePrice);
        copy.setCeeKeeCostPrice(ceeKeeCostPrice);
        copy.setCeeKeeCostRuleId(ceeKeeCostRuleId);
        copy.setCeekeeSalesPrice(ceekeeSalesPrice);
        copy.setCeeKeeSalesRuleId(ceeKeeSalesRuleId);
        copy.setCeeKeeSalesRulePriceType(ceeKeeSalesRulePriceType);
        copy.setCeeKeeSalesRulePriceValue(ceeKeeSalesRulePriceValue);
        copy.setCeeKeeSalesRuleRefined(isCeeKeeSalesRuleRefined);
        copy.setCeekeeInvoiceType(ceekeeInvoiceType);
        copy.setHotelSpecialServiceList(hotelSpecialServiceList != null ? new ArrayList<>(hotelSpecialServiceList) : null);
        copy.setHotelSpecialTags(hotelSpecialTags != null ? new ArrayList<>(hotelSpecialTags) : new ArrayList<>());
        copy.setNeedIdentityCard(isNeedIdentityCard);
        copy.setIdentityCardTypes(identityCardTypes != null ? new ArrayList<>(identityCardTypes) : null);
        copy.setUnifiedPriceType(unifiedPriceType);
        copy.setNdentityCardType(ndentityCardType);
        copy.setNeedEnglishName(isNeedEnglishName);
        copy.setPotentialIncome(potentialIncome);
        copy.setRecommendTags(recommendTags != null ? new ArrayList<>(recommendTags) : null);
        copy.setSettleType(settleType);
        copy.setInsureInfos(insureInfos != null ? new ArrayList<>(insureInfos) : null);
        copy.setShieldGross(isShieldGross);
        copy.setPromotions(promotions != null ? new ArrayList<>(promotions) : null);
        copy.setBedGroups(bedGroups != null ? new ArrayList<>(bedGroups) : null);
        copy.setCheckInDesList(checkInDesList != null ? new ArrayList<>(checkInDesList) : null);
        copy.setFeeInfo(feeInfo);
        copy.setSaveMoney(saveMoney);
        copy.setCancelDesc(cancelDesc);
        copy.setHighlightCancelDescTag(isHighlightCancelDescTag);
        copy.setBrandCode(brandCode);
        copy.setExtendInfo(extendInfo);
        copy.setRecommendTopTags(recommendTopTags);
        copy.setCancelPolicyTags(cancelPolicyTags);
        copy.setPricing(isPricing);
        copy.setPolicyUsage(policyUsage);
        copy.setModifyCancelAndConfirm(isModifyCancelAndConfirm);
        copy.setGifts(gifts);
        copy.setMakeDiscountsPrice(makeDiscountsPrice);
        copy.setNoBookableText(noBookableText);
        copy.setSupplierSupport(supplierSupport);
        copy.setRecommendRuleInfos(recommendRuleInfos != null ? new ArrayList<>(recommendRuleInfos) : new ArrayList<>());
        copy.setRecommendRuleId(recommendRuleId);
        copy.setScenarioValue(scenarioValue);
        copy.setOrginalPolicyId(orginalPolicyId);
        copy.setPolicyProduct(policyProduct);
        copy.setGoodsTag(goodsTag);
        copy.setPromotion(promotion);
        copy.setTravelStandardCashBackPrice(travelStandardCashBackPrice);
        copy.setSaveMoneyPrice(saveMoneyPrice);
        copy.setGroupCouponPrice(groupCouponPrice);
        copy.setNormalCoupons(normalCoupons != null ? new ArrayList<>(normalCoupons) : null);
        copy.setSMEBorrow(isSMEBorrow);
        copy.setAutoSyncRoomStatus(autoSyncRoomStatus);
        copy.setAutoSyncRoomPrice(autoSyncRoomPrice);
        copy.setPolicyHasInstantConfim(policyHasInstantConfim);
        return copy;
    }
}