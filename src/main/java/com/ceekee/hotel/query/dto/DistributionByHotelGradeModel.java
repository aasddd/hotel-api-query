package com.ceekee.hotel.query.dto;

import lombok.Data;
import java.util.List;

/**
 * 按酒店等级分销模型
 */
@Data
public class DistributionByHotelGradeModel {

    /**
     * 投放等级
     */
    private List<String> Grades;

    /**
     * 企业Id
     */
    private List<Long> EnterpriseIds;

    /**
     * 是否针对所有分销渠道
     */
    private int AllEnterprise;
}