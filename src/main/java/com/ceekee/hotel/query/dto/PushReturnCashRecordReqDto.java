package com.ceekee.hotel.query.dto;


import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 推送返现记录请求DTO
 */
@Data
public class PushReturnCashRecordReqDto {

    /**
     * 添加类型 1返现记录、2待生效记录
     */
    private Integer addType;

    /**
     * 企业id
     */
    private Long enterpriseId;

    /**
     * 扣款账户id
     */
    private Long accountId;

    /**
     * 会员id
     */
    private Long memberId;

    /**
     * 业务线
     */
    private Integer productType;

    /**
     * 订单编号
     */
    private Long orderNo;

    /**
     * 预订人
     */
    private String bookingPerson;

    /**
     * 预订人部门
     */
    private String bookingDept;

    /**
     * 行程信息
     */
    private String travelInfo;

    /**
     * 出行人
     */
    private String travelingPerson;

    /**
     * 出行人部门
     */
    private String travelingDept;

    /**
     * 是否两人同住
     */
    private Boolean isShare;

    /**
     * 实际入住晚数
     */
    private Integer roomNight;

    /**
     * 实际房间均价
     */
    private BigDecimal price;

    /**
     * 房间差标
     */
    private BigDecimal travelStandardPrice;

    /**
     * 差标内节省
     */
    private BigDecimal savePriceWithStandard;

    /**
     * 奖励金额
     */
    private BigDecimal rewardPrice;

    /**
     * 返现生效时间
     */
    private String rewardTime;

    /**
     * 实际节省成本 =  差标内节省 - 奖励金额
     */
    private BigDecimal actualSavePrice;

    /**
     * 行程信息DTO
     */
    @Data
    public static class TravalInfoDto {

        /**
         * 酒店
         */
        private String productInfo;

        /**
         * 床型
         */
        private String productName;

        /**
         * 入住时间
         */
        private String departureDate;

        /**
         * 离店时间
         */
        private String arrivalDate;
    }
}