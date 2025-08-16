package com.ceekee.hotel.query.utils;

import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;
import com.ceekee.hotel.query.enums.*;
import com.ceekee.hotel.query.exceptions.BusinessException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 政策ID生成器
 */
@Slf4j
@Data
@Component
public class PolicyIdGenerator {

    public static final int LATEST_VERSION = 3;
    private static final int ADD_ROOM_ID_POLICY_VERSION = 4;
    private static final int LOCAL_POLICY_VERSION = 5;
    private static final String SEPARATOR = ":";

    /**
     * 政策id生成版本号,以前则当做第0版本
     */
    private Integer version;

    /**
     * 供应商酒店id,次字段不能删除。有些供应商不加上这个，会导致不同酒店生成的政策id相同。比如华住
     */
    private String supplierHotelCode;

    /**
     * 房型ID
     */
    private String roomId;

    /**
     * 房价代码
     */
    private String rateCode;

    /**
     * 短政策ID
     */
    private String shortPolicyId;

    /**
     * 长政策ID
     */
    private String longPolicyId;

    /**
     * 是否走会员接口
     */
    private Boolean isMemberPriceApi;

    /**
     * 是否托管
     */
    private Boolean isSigned;

    /**
     * 是否是真正的会员价
     */
    private Boolean isRealMemberPrice;

    /**
     * 是否托管价配置，区别分销(注意：最终的卖价不一定就是托管价格)
     */
    private Boolean isTrustPriceSet;

    /**
     * 供应商类型
     */
    private SupplierTypeEnum supplierType;

    /**
     * 早餐数量
     */
    private BreakfastEnum breakfastType;

    /**
     * 开票方类型
     * 注：开票方(美团需要区分)
     */
    private Integer invoiceModel;

    /**
     * 取消规则
     */
    private CancelRuleEnum cancelRuleType;

    /**
     * 是否是从数据库获取到的价格
     */
    private Boolean isGetPriceFromLocalDB;

    /**
     * 注册供应商会员的手机号
     */
    private String registerPhoneNumber = "";

    private Boolean isPackage;

    private String ckRoomId;

    /**
     * 收益类型
     */
    private IncomeTypeEnum incomeType;

    /**
     * 思客发票类型
     */
    private InvoiceTitleEnum ceekeeInvoiceType;

    /**
     * 政策ID的组成部分
     */
    private List<String> summaryPartsOfPolicyId = new ArrayList<>();

    /**
     * 多个bool字段定位为标志枚举
     */
    public enum BoolItemEnum {
        NONE(0),
        MEMBER_PRICE_API(1),
        SIGNED(2),
        REAL_MEMBER_PRICE(4),
        TRUST_PRICE_SET(8);

        private final int value;

        BoolItemEnum(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    public PolicyIdGenerator() {}

    /**
     * 生成长政策id和短政策id
     */
    public PolicyIdResult generatePolicyId() {
        // 注意： 每次修改政策id生成规则的时候，要修改LATEST_VERSION 值。
        // 原因：供应商房型政策缓存共享，只发部分服务器时，可能会导致政策解析失败
        switch (this.version != null ? this.version : 0) {
            case 0:
                PolicyIdGeneratorV0.generatePolicyId(this);
                break;
            case 1:
                PolicyIdGeneratorV1.generatePolicyId(this);
                break;
            case 2:
                PolicyIdGeneratorV2.generatePolicyId(this);
                break;
            default:
                PolicyIdGeneratorV3.generatePolicyId(this);
                break;
        }

        return new PolicyIdResult(this.shortPolicyId, this.longPolicyId);
    }

    /**
     * 解析政策id构造函数
     */
    public PolicyIdGenerator(String policyId, boolean isLongPolicyId, boolean isInternational) {
        if (!StringUtils.hasText(policyId)) {
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_1001, "非法政策:不能为空");
        }

        if (!isInternational) {
            this.summaryPartsOfPolicyId = Arrays.stream(policyId.split("\\$\\$|_PC|_C"))
                    .filter(StringUtils::hasText)
                    .collect(Collectors.toList());

            if (isLongPolicyId) {
                this.longPolicyId = policyId;
            } else {
                this.shortPolicyId = policyId;
            }

            int tryTimes = 1;
            boolean resolved = false;

            while (!resolved && tryTimes <= 2) {
                try {
                    resolveFirstPart();
                    switch (this.version != null ? this.version : 0) {
                        case 0:
                            PolicyIdGeneratorV0.resolvePolicyId(this);
                            break;
                        case 1:
                            PolicyIdGeneratorV1.resolvePolicyId(this);
                            break;
                        case 2:
                            PolicyIdGeneratorV2.resolvePolicyId(this);
                            break;
                        case 3:
                        case 4:
                        case 5:
                            PolicyIdGeneratorV3.resolvePolicyId(this);
                            break;
                        default:
                            break;
                    }
                    resolved = true;
                } catch (Exception ex) {
                    if (tryTimes < 2) {
                        // _C 分隔的时候，有的供应商数据中会有C导致分隔出问题。比如_C。
                        // CORLKANGBO是供应商数据，_C命中了我们的规则，但是不是我们预先设计的逻辑。
                        // 所以，复制政策还是改为_PC
                        tryTimes++;
                        this.summaryPartsOfPolicyId = Arrays.stream(policyId.split("\\$\\$|_PC"))
                                .filter(StringUtils::hasText)
                                .collect(Collectors.toList());
                    } else {
//                        DingdingMsgHelper.sendWechatErrorMsgAsync("政策id解析失败",
//                                String.format("警告信息：解析政策id异常\n政策id：%s\n异常信息：%s", policyId, ex.getMessage()));
                        throw new BusinessException(ResponseCodeEnum.RESP_CODE_1001, "政策id非法");
                    }
                }
            }
        } else {
            this.summaryPartsOfPolicyId = Arrays.stream(policyId.split("::"))
                    .filter(StringUtils::hasText)
                    .collect(Collectors.toList());

            if (isLongPolicyId) {
                this.longPolicyId = policyId;
            }

            if (!summaryPartsOfPolicyId.isEmpty()) {
                switch (summaryPartsOfPolicyId.get(0)) {
                    case "0":
                        PolicyIdGeneratorV0.resolveInternationalPolicyId(this);
                        break;
                    default:
                        break;
                }
            }
        }
    }

    /**
     * 解析政策第一部分：获取生成政策id的版本号，供应商类型
     */
    public SupplierTypeEnum resolveFirstPart() {
        int supplierTypeValue = 0;
        int versionFromPolicyId = 0;

        if (summaryPartsOfPolicyId.isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_1001, "非法政策:政策ID格式错误");
        }

        String[] firstPartItems = summaryPartsOfPolicyId.get(0).split(SEPARATOR);

        if (firstPartItems.length > 1) {
            try {
                versionFromPolicyId = Integer.parseInt(firstPartItems[0]);
                supplierTypeValue = Integer.parseInt(firstPartItems[1]);
                this.version = versionFromPolicyId;
            } catch (NumberFormatException e) {
                throw new BusinessException(ResponseCodeEnum.RESP_CODE_1001, "非法政策:版本号或供应商类型格式错误");
            }
        } else {
            try {
                supplierTypeValue = Integer.parseInt(firstPartItems[0]);
            } catch (NumberFormatException e) {
                throw new BusinessException(ResponseCodeEnum.RESP_CODE_1001, "非法政策:供应商类型格式错误");
            }
        }

        this.supplierType = SupplierTypeEnum.valueOf(supplierTypeValue);
        this.version = versionFromPolicyId;

        if ((versionFromPolicyId == ADD_ROOM_ID_POLICY_VERSION || versionFromPolicyId == LOCAL_POLICY_VERSION)
                && firstPartItems.length > 2) {
            this.ckRoomId = firstPartItems[2];
        }

        if (supplierTypeValue == 0) {
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_1001, "非法政策:无法确定供应商类型");
        }

        return this.supplierType;
    }

    /**
     * 解析标志枚举值
     */
    public void resolveFlagEnum(String flagEnumValueStr) {
        try {
            int flagValue = Integer.parseInt(flagEnumValueStr);
            Set<BoolItemEnum> boolItems = BitwiseUtil.getCollection(flagValue, BoolItemEnum.class);

            for (BoolItemEnum item : boolItems) {
                switch (item) {
                    case MEMBER_PRICE_API:
                        this.isMemberPriceApi = true;
                        break;
                    case SIGNED:
                        this.isSigned = true;
                        break;
                    case REAL_MEMBER_PRICE:
                        this.isRealMemberPrice = true;
                        break;
                    case TRUST_PRICE_SET:
                        this.isTrustPriceSet = true;
                        break;
                    default:
                        break;
                }
            }
        } catch (NumberFormatException e) {
            LogUtils.error(log, "解析标志枚举值失败", e, flagEnumValueStr);
        }
    }

    /**
     * 为复制政策生成政策id
     */
    public static String generateCopiedPolicyId(String originalShortPolicyId, SupplierTypeEnum supplierType,
                                                BreakfastEnum breakfastr, CancelRuleEnum cancelRule,
                                                IncomeTypeEnum incomeType, InvoiceTitleEnum invoiceType) {
        String result = originalShortPolicyId;

        if (invoiceType != null) {
            String invoiceHash = String.valueOf(invoiceType.hashCode());

            if (result.contains("_PC")) {
                String[] policyParts = result.split("_PC");
                List<String> prefixParts = new ArrayList<>(Arrays.asList(policyParts[0].split(SEPARATOR)));

                if (!prefixParts.isEmpty()) {
                    prefixParts.set(prefixParts.size() - 1, invoiceHash);
                }

                StringBuilder newPcPolicyId = new StringBuilder(String.join(SEPARATOR, prefixParts));

                for (int i = 1; i < policyParts.length; i++) {
                    newPcPolicyId.append("_PC").append(policyParts[i]);
                }

                result = newPcPolicyId.toString();
            } else {
                List<String> parts = new ArrayList<>(Arrays.asList(result.split(SEPARATOR)));
                if (!parts.isEmpty()) {
                    parts.set(parts.size() - 1, invoiceHash);
                }
                result = String.join(SEPARATOR, parts);
            }
        }

        result += String.format("_PC%d%s%d%s%d",
                supplierType.hashCode(), SEPARATOR,
                breakfastr.hashCode(), SEPARATOR,
                cancelRule.hashCode());

        if (incomeType != null) {
            result += SEPARATOR + incomeType.hashCode();
        }

        return result;
    }

    /**
     * 生成带房型ID的政策ID
     */
    public static String generatePolicyIdAddRoomId(String shortPolicyId, RoomTypeInfoDto roomTypeInfo,
                                                   Integer version, InvoiceTitleEnum invoice) {
        if (version == null || version < 4) {
            return shortPolicyId;
        }

        List<String> policySplit = new ArrayList<>(Arrays.asList(shortPolicyId.split(SEPARATOR)));
        StringBuilder newPolicyId = new StringBuilder();

        for (int i = 0; i < policySplit.size(); i++) {
            if (i == 0) {
                if (version == 5) {
                    newPolicyId.append(LOCAL_POLICY_VERSION).append(SEPARATOR);
                } else {
                    newPolicyId.append(ADD_ROOM_ID_POLICY_VERSION).append(SEPARATOR);
                }
            } else if (i == 1 && policySplit.get(i).contains("$$")) {
                String[] policyShortSplit = policySplit.get(i).split("\\$\\$");
                for (int j = 0; j < policyShortSplit.length; j++) {
                    if (j == 0) {
                        String roomIdStr = roomTypeInfo.getCkRoomId() != null && roomTypeInfo.getCkRoomId() > 0
                                ? roomTypeInfo.getCkRoomId().toString()
                                : roomTypeInfo.getId();
                        newPolicyId.append(policyShortSplit[j]).append(SEPARATOR).append(roomIdStr).append("$$");
                    } else {
                        newPolicyId.append(policyShortSplit[j]).append(SEPARATOR);
                    }
                }
            } else if (i == 2 && policySplit.get(i).contains("$$")) {
                String[] policyShortSplit = policySplit.get(i).split("\\$\\$");
                for (int j = 0; j < policyShortSplit.length; j++) {
                    if (j == 0) {
                        String roomIdStr = roomTypeInfo.getCkRoomId() != null && roomTypeInfo.getCkRoomId() > 0
                                ? roomTypeInfo.getCkRoomId().toString()
                                : roomTypeInfo.getId();
                        newPolicyId.append(roomIdStr).append("$$");
                    } else {
                        newPolicyId.append(policyShortSplit[j]).append(SEPARATOR);
                    }
                }
            } else {
                newPolicyId.append(policySplit.get(i)).append(SEPARATOR);
            }
        }

        if (invoice != null) {
            if (newPolicyId.toString().contains("_PC")) {
                String[] policyPCSplit = newPolicyId.toString().split("_PC");
                StringBuilder newPcPolicyId = new StringBuilder();

                for (int j = 0; j < policyPCSplit.length; j++) {
                    if (j == 0) {
                        newPcPolicyId.append(policyPCSplit[j]).append(SEPARATOR).append(invoice.hashCode()).append("_PC");
                    } else {
                        newPcPolicyId.append(policyPCSplit[j]).append("_PC");
                    }
                }

                return newPcPolicyId.toString().replaceAll("_PC$", "");
            } else {
                newPolicyId.append(invoice.hashCode()).append(SEPARATOR);
            }
        }

        return newPolicyId.toString().replaceAll(SEPARATOR + "$", "");
    }

    /**
     * 获取最新版本号
     */
    public static int getLatestVersion() {
        return LATEST_VERSION;
    }

    /**
     * 政策ID生成结果
     */
    public static class PolicyIdResult {
        private final String shortPolicyId;
        private final String longPolicyId;

        public PolicyIdResult(String shortPolicyId, String longPolicyId) {
            this.shortPolicyId = shortPolicyId;
            this.longPolicyId = longPolicyId;
        }

        public String getShortPolicyId() {
            return shortPolicyId;
        }

        public String getLongPolicyId() {
            return longPolicyId;
        }
    }
}