package com.ceekee.hotel.query.dto.policyquery;

import com.ceekee.hotel.query.enums.InvoiceTitleEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 发票类型结果类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceTypeResult {
    /**
     * 思客发票类型
     */
    private Integer ceekeeInvoiceType;

    /**
     * 票据类型描述
     */
    private String ticketType;
}