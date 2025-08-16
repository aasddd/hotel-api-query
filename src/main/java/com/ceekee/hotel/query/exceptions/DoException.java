package com.ceekee.hotel.query.exceptions;

import com.ceekee.hotel.query.enums.ResponseCodeEnum;

public class DoException extends RuntimeException {

    private ResponseCodeEnum errorCode;
    private String errorMsg;

    public DoException() {
        super();
    }

    public DoException(String message) {
        super(message);
    }

    public DoException(String message, Throwable cause) {
        super(message, cause);
    }

    public DoException(Throwable cause) {
        super(cause);
    }

    public DoException(ResponseCodeEnum errorCode, String errorMsg) {
        super(errorCode.toString() + ":" + errorMsg);
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
    }

    public ResponseCodeEnum getErrorCode() {
        return errorCode;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorCode(ResponseCodeEnum errorCode) {
        this.errorCode = errorCode;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    @Override
    public String toString() {
        if (errorCode != null && errorMsg != null) {
            return String.format("DoException: %s - %s", errorCode.getCode(), errorMsg);
        }
        return super.toString();
    }
}