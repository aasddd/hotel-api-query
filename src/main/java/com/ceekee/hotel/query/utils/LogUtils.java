package com.ceekee.hotel.query.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.slf4j.helpers.MessageFormatter;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LogUtils {
    private static final LogMaskUtils maskUtils = new LogMaskUtils();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    public static final String TRACE_ID = "traceId";

    // ========== TraceId 相关方法 ==========
    public static void setTraceId() {
        MDC.put(TRACE_ID, generateTraceId());
    }

    /**
     * 设置指定的 traceId（用于异步场景）
     */
    public static void setTraceId(String traceId) {
        if (traceId != null) {
            MDC.put(TRACE_ID, traceId);
        }
    }

    public static String getTraceId() {
        return MDC.get(TRACE_ID);
    }

    public static void removeTraceId() {
        MDC.remove(TRACE_ID);
    }

    private static String generateTraceId() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

    // ========== 设置业务过滤字段的方法 ==========
    /**
     * 设置过滤字段到 MDC，用于日志中的 filter1, filter2 等字段
     */
    public static void setFilter(String filter1, String filter2) {
        if (filter1 != null) MDC.put("filter1", filter1);
        if (filter2 != null) MDC.put("filter2", filter2);
    }

    public static void clearFilter() {
        MDC.remove("filter1");
        MDC.remove("filter2");
    }

    // ========== 通用方法：创建消息对象 ==========
    private static Object createMessageObject(Object content) {
        if (content == null) return null;

        // 如果已经是脱敏后的对象，直接返回
        return maskUtils.maskSensitiveInfo(content);
    }

    private static String createSimpleMessage(String content) {
        return content;
    }

    // ========== Info 日志方法 ==========
    /**
     * 带占位符的格式化日志
     */
    public static void info(Logger logger, String format, Object... args) {
        String formattedMessage = MessageFormatter.arrayFormat(format, args).getMessage();
        logger.info(formattedMessage);
    }

    /**
     * 直接输出对象（自动脱敏，message字段为对象）
     * 你的logback配置中的 <jsonMessage fieldName="message"/> 会处理这个
     */
    public static void info(Logger logger, Object jsonObject) {
        Object messageObj = createMessageObject(jsonObject);
        // 这里直接传递对象，logback的jsonMessage会把它序列化为JSON
        logger.info("{}", messageObj);
    }

    /**
     * 直接输出原始字符串
     */
    public static void info(Logger logger, String message) {
        logger.info(message);
    }

    /**
     * 带描述的对象日志 - 创建包含描述和数据的结构
     */
    public static void info(Logger logger, String description, Object jsonObject) {
        Object maskedObj = maskUtils.maskSensitiveInfo(jsonObject);
        Map<String, Object> messageStruct = new HashMap<>();
        messageStruct.put("description", description);
        messageStruct.put("data", maskedObj);
        logger.info("{}", messageStruct);
    }

    /**
     * 业务日志 - 带过滤字段的日志（临时设置filter字段）
     */
    public static void infoBusiness(Logger logger, Object jsonObject, String filter1, String filter2) {
        try {
            setFilter(filter1, filter2);
            Object messageObj = createMessageObject(jsonObject);
            logger.info("{}", messageObj);
        } finally {
            clearFilter();
        }
    }

    // ========== Debug 日志方法 ==========
    public static void debug(Logger logger, String format, Object... args) {
        String formattedMessage = MessageFormatter.arrayFormat(format, args).getMessage();
        logger.debug(formattedMessage);
    }

    public static void debug(Logger logger, Object jsonObject) {
        Object messageObj = createMessageObject(jsonObject);
        logger.debug("{}", messageObj);
    }

    public static void debug(Logger logger, String message) {
        logger.debug(message);
    }

    public static void debug(Logger logger, String description, Object jsonObject) {
        Object maskedObj = maskUtils.maskSensitiveInfo(jsonObject);
        Map<String, Object> messageStruct = new HashMap<>();
        messageStruct.put("description", description);
        messageStruct.put("data", maskedObj);
        logger.debug("{}", messageStruct);
    }

    public static void debugBusiness(Logger logger, Object jsonObject, String filter1, String filter2) {
        try {
            setFilter(filter1, filter2);
            Object messageObj = createMessageObject(jsonObject);
            logger.debug("{}", messageObj);
        } finally {
            clearFilter();
        }
    }

    // ========== Error 日志方法 ==========
    public static void error(Logger logger, String message) {
        logger.error(message);
    }

    public static void error(Logger logger, String format, Throwable throwable, Object... args) {
        String formattedMessage = MessageFormatter.arrayFormat(format, args).getMessage();
        logger.error(formattedMessage, throwable);
    }

    public static void error(Logger logger, Object jsonObject, Throwable throwable) {
        Object messageObj = createMessageObject(jsonObject);
        logger.error("{}", messageObj, throwable);
    }

    public static void error(Logger logger, String description, Object jsonObject, Throwable throwable) {
        Object maskedObj = maskUtils.maskSensitiveInfo(jsonObject);
        Map<String, Object> messageStruct = new HashMap<>();
        messageStruct.put("description", description);
        messageStruct.put("data", maskedObj);
        logger.error("{}", messageStruct, throwable);
    }

    public static void errorBusiness(Logger logger, Object jsonObject, Throwable throwable, String filter1, String filter2) {
        try {
            setFilter(filter1, filter2);
            error(logger, jsonObject, throwable);
        } finally {
            clearFilter();
        }
    }

    // ========== 特殊方法：完全自定义message结构 ==========
    /**
     * 完全自定义message内容的日志方法
     * 适用于需要精确控制输出JSON结构的场景
     */
    public static void infoCustomMessage(Logger logger, Map<String, Object> customMessage, String filter1, String filter2) {
        try {
            setFilter(filter1, filter2);

            // 对customMessage中的敏感信息进行脱敏
            Object maskedMessage = maskUtils.maskSensitiveInfo(customMessage);
            logger.info("{}", maskedMessage);
        } finally {
            MDC.remove("filter1");
            MDC.remove("filter2");
        }
    }

    // ========== 性能监控专用方法 ==========
    /**
     * 性能监控日志
     * @param logger 日志记录器
     * @param operation 操作名称
     * @param description 描述信息
     * @param guid 请求唯一标识
     * @param elapsedTime 耗时(毫秒)
     * @param memberId 用户ID
     * @param additionalData 额外数据
     */
    public static void logPerformance(Logger logger, String operation, String description,
                                      String guid, long elapsedTime, String memberId, Object additionalData) {
        Map<String, Object> performanceData = new HashMap<>();
        performanceData.put("operation", operation);
        performanceData.put("description", description);
        performanceData.put("guid", guid);
        performanceData.put("elapsedTime", elapsedTime);
        performanceData.put("memberId", memberId);
        performanceData.put("timestamp", System.currentTimeMillis());
        performanceData.put("logType", "performance");

        if (additionalData != null) {
            performanceData.put("additionalData", additionalData);
        }

        try {
            setFilter(operation, memberId);

            // 根据耗时判断日志级别
            if (elapsedTime > 5000) { // 超过5秒用error
                performanceData.put("performanceLevel", "CRITICAL");
                Object maskedData = maskUtils.maskSensitiveInfo(performanceData);
                logger.error("{}", maskedData);
            } else if (elapsedTime > 2000) { // 超过2秒用warning (info级别)
                performanceData.put("performanceLevel", "WARNING");
                Object maskedData = maskUtils.maskSensitiveInfo(performanceData);
                logger.warn("{}", maskedData);
            } else if (elapsedTime > 1000) { // 超过1秒用info
                performanceData.put("performanceLevel", "INFO");
                Object maskedData = maskUtils.maskSensitiveInfo(performanceData);
                logger.info("{}", maskedData);
            } else {
                performanceData.put("performanceLevel", "DEBUG");
                Object maskedData = maskUtils.maskSensitiveInfo(performanceData);
                logger.debug("{}", maskedData);
            }
        } finally {
            clearFilter();
        }
    }

    /**
     * 简化版性能日志
     */
    public static void logPerformance(Logger logger, String operation, String description,
                                      long elapsedTime, String memberId) {
        logPerformance(logger, operation, description, null, elapsedTime, memberId, null);
    }

    /**
     * 业务警告日志 - 替代 saveWarningInfosV2
     * @param logger 日志记录器
     * @param title 标题/描述
     * @param details 详细信息
     * @param elapsedTime 耗时
     * @param operation 操作名称
     * @param memberId 用户ID
     * @param additionalInfo 额外信息
     */
    public static void logBusinessWarning(Logger logger, String title, String details,
                                          long elapsedTime, String operation,
                                          String memberId, String additionalInfo) {
        Map<String, Object> warningData = new HashMap<>();
        warningData.put("title", title);
        warningData.put("details", details);
        warningData.put("elapsedTime", elapsedTime);
        warningData.put("operation", operation);
        warningData.put("memberId", memberId);
        warningData.put("additionalInfo", additionalInfo);
        warningData.put("logType", "business_warning");
        warningData.put("timestamp", System.currentTimeMillis());

        try {
            setFilter(operation, memberId);
            Object maskedData = maskUtils.maskSensitiveInfo(warningData);
            logger.warn("{}", maskedData);
        } finally {
            clearFilter();
        }
    }

    /**
     * 业务错误日志 - 替代 saveErrorInfos
     * @param logger 日志记录器
     * @param title 错误标题
     * @param throwable 异常信息
     * @param details 详细信息
     * @param operation 操作名称
     * @param memberId 用户ID
     */
    public static void logBusinessError(Logger logger, String title, Throwable throwable,
                                        String details, String operation, String memberId) {
        Map<String, Object> errorData = new HashMap<>();
        errorData.put("title", title);
        errorData.put("details", details);
        errorData.put("operation", operation);
        errorData.put("memberId", memberId);
        errorData.put("logType", "business_error");
        errorData.put("timestamp", System.currentTimeMillis());

        if (throwable != null) {
            errorData.put("exceptionClass", throwable.getClass().getSimpleName());
            errorData.put("exceptionMessage", throwable.getMessage());
        }

        try {
            setFilter(operation, memberId);
            Object maskedData = maskUtils.maskSensitiveInfo(errorData);
            logger.error("{}", maskedData, throwable);
        } finally {
            clearFilter();
        }
    }

    /**
     * 超时日志专用方法
     * @param logger 日志记录器
     * @param title 标题
     * @param guid 请求ID
     * @param timeElapsed 总耗时
     * @param timeDistribution 时间分布
     * @param requestBody 请求体
     * @param operation 操作名称
     * @param memberId 用户ID
     */
    public static void logTimeout(Logger logger, String title, String guid, long timeElapsed,
                                  String timeDistribution, Object requestBody, String operation, String memberId) {
        Map<String, Object> timeoutData = new HashMap<>();
        timeoutData.put("title", title);
        timeoutData.put("guid", guid);
        timeoutData.put("timeElapsed", timeElapsed);
        timeoutData.put("timeDistribution", timeDistribution);
        timeoutData.put("requestBody", requestBody);
        timeoutData.put("operation", operation);
        timeoutData.put("memberId", memberId);
        timeoutData.put("logType", "timeout");
        timeoutData.put("timestamp", System.currentTimeMillis());

        try {
            setFilter(operation, memberId);
            Object maskedData = maskUtils.maskSensitiveInfo(timeoutData);

            // 根据超时严重程度选择日志级别
            if (timeElapsed > 10000) { // 超过10秒用error
                logger.error("{}", maskedData);
            } else {
                logger.warn("{}", maskedData);
            }
        } finally {
            clearFilter();
        }
    }

}