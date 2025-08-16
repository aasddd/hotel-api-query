package com.ceekee.hotel.query.utils;

import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import com.sun.jna.Structure;

import java.util.*;

public class ConstantDatas {
    public static final String BOOK_CHECK_FILTER_ROOM = "bookCheckFilterRoom:";

    public static final Set<String> HIGH_GRADE = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("A", "B", "C", "D"))
    );

    public static final Set<SupplierTypeEnum> MONOMER_TRUST_SUPPLIER_TYPES = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    SupplierTypeEnum.MEI_TUAN,
                    SupplierTypeEnum.FU_XUN,
                    SupplierTypeEnum.LV_YUN,
                    SupplierTypeEnum.YI_KE_TRUST
            ))
    );

    /**
     * 六大集团
     */
    public static final Set<SupplierTypeEnum> GROUP_SUPPLIER =  Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    SupplierTypeEnum.HUA_ZHU,
                    SupplierTypeEnum.RU_JIA,
                    SupplierTypeEnum.YA_DUO,
                    SupplierTypeEnum.DONG_CHENG,
                    SupplierTypeEnum.RE_ZEN,
                    SupplierTypeEnum.JIN_JIANG,
                    SupplierTypeEnum.JIN_JIANG_TRAVEL

            ))
    );

    /**
     * 支持每日价格计算的供应商类型
     */
    public static final Set<SupplierTypeEnum> SUPPLIER_TYPES_FOR_DAILY_PRICE = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    SupplierTypeEnum.HUA_ZHU,
                    SupplierTypeEnum.CTRIP,
                    SupplierTypeEnum.MEI_TUAN,
                    SupplierTypeEnum.NEW_FEI_ZHU,
                    SupplierTypeEnum.AX_FEI_ZHU
            ))
    );
    public static final List<String> HUAZHU_DISTRIBUTION_CARD = List.of("VCENTCRM1167432941");



    /// <summary>
    /// 查价时不是固定超时时间的供应商
    /// </summary>
    public static Set<SupplierTypeEnum> NOT_FIX_TIMEOUT_SUPPLIER  = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    SupplierTypeEnum.CTRIP,
                    SupplierTypeEnum.MEI_TUAN,
                    SupplierTypeEnum.TONG_CHENG_DIRECT,
                    SupplierTypeEnum.NEW_FEI_ZHU,
                    SupplierTypeEnum.AZGO,
                    SupplierTypeEnum.CEEKEE,
                    SupplierTypeEnum.CEEKEE_TRUST,

                    SupplierTypeEnum.HUA_ZHU,
                    SupplierTypeEnum.RU_JIA,
                    SupplierTypeEnum.YA_DUO,
                    SupplierTypeEnum.DONG_CHENG,
                    SupplierTypeEnum.RE_ZEN,
                    SupplierTypeEnum.JIN_JIANG,
                    SupplierTypeEnum.JIN_JIANG_TRAVEL,
                    SupplierTypeEnum.BI_GUI_YUAN,
                    SupplierTypeEnum.GE_LIN,
                    SupplierTypeEnum.QIU_GUO
            ))
    );
}
