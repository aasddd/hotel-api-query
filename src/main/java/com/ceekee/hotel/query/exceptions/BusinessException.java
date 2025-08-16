package com.ceekee.hotel.query.exceptions;

import com.ceekee.hotel.query.enums.ResponseCodeEnum;
import lombok.Data;

@Data
public class BusinessException extends RuntimeException {
    private ResponseCodeEnum responseCode;
    private String message;

    public BusinessException(ResponseCodeEnum responseCode, String message) {
        super(message);
        this.responseCode = responseCode;
        this.message = message;
    }
}