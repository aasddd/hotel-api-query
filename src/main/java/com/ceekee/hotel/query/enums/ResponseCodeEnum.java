package com.ceekee.hotel.query.enums;

import lombok.Getter;

@Getter
public enum ResponseCodeEnum {

    RESP_CODE_0000("0000", "查询成功有结果"),
    RESP_CODE_0001("0001", "查询成功无结果"),
    RESP_CODE_0009("0009", "弹窗提示"),
    RESP_CODE_1000("1000", "参数错误"),
    RESP_CODE_1001("1001", "缺少参数"),
    RESP_CODE_1002("1002", "参数类型错误"),
    RESP_CODE_1003("1003", "参数值错误，如超出取值范围等"),
    RESP_CODE_2000("2000", "数据错误"),
    RESP_CODE_2001("2001", "连接数据库失败"),
    RESP_CODE_2002("2002", "添加失败"),
    RESP_CODE_2003("2003", "查询失败"),
    RESP_CODE_2004("2004", "更新失败"),
    RESP_CODE_2005("2005", "删除失败"),
    RESP_CODE_2006("2006", "查询超出限定次数"),
    RESP_CODE_2007("2007", "政策无效"),
    RESP_CODE_2008("2008", "价格变动"),
    RESP_CODE_2009("2009", "可订检查"),
    RESP_CODE_3000("3000", "网络错误"),
    RESP_CODE_3001("3001", "网络连接失败"),
    RESP_CODE_3002("3002", "拒绝访问(未授权)"),
    RESP_CODE_3003("3003", "网络连接超时"),
    RESP_CODE_7000("7000", "程序执行错误"),
    RESP_CODE_8000("8000", "认证错误"),
    RESP_CODE_8001("8001", "帐号不存在或者密码错误"),
    RESP_CODE_9000("9000", "报文错误"),
    RESP_CODE_9001("9001", "服务名称错误或尚未提供指定服务");

    private final String code;
    private final String message;

    ResponseCodeEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static ResponseCodeEnum getByCode(String code) {
        for (ResponseCodeEnum responseCode : values()) {
            if (responseCode.code.equals(code)) {
                return responseCode;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return String.format("%s(%s): %s", name(), code, message);
    }
}