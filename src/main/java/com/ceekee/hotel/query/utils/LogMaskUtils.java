package com.ceekee.hotel.query.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class LogMaskUtils {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    // 需要脱敏的字段
    private static final String[] SENSITIVE_FIELDS = {"password", "creditCard", "phone"};

    /**
     * 脱敏敏感信息
     */
    public Object maskSensitiveInfo(Object obj) {
        if (obj == null) return null;

        try {
            // 转换为JsonNode处理
            JsonNode jsonNode = objectMapper.valueToTree(obj);

            // 如果不是对象节点，直接返回原对象
            if (!jsonNode.isObject()) {
                return obj;
            }

            ObjectNode objectNode = (ObjectNode) jsonNode;

            // 脱敏处理
            for (String field : SENSITIVE_FIELDS) {
                if (objectNode.has(field)) {
                    objectNode.put(field, "***");
                }
            }

            return objectMapper.treeToValue(objectNode, obj.getClass());
        } catch (Exception e) {
            // 处理转换失败的情况（如非JSON对象）
            return obj;
        }
    }
}