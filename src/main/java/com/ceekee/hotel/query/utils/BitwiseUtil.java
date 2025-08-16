package com.ceekee.hotel.query.utils;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class BitwiseUtil {
    public static <E extends Enum<E>> Set<E> getCollection(int flagValue, Class<E> enumClass) {
        Set<E> result = new LinkedHashSet<>();

        // 获取所有枚举常量
        E[] constants = enumClass.getEnumConstants();

        // 用 value -> enum 常量的映射，方便查找
        Map<Integer, E> valueMap = new HashMap<>();
        for (E constant : constants) {
            try {
                Field f = enumClass.getField(constant.name());
                int intValue = ((Number) f.get(null)).intValue();
                valueMap.put(intValue, constant);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // 按位解析
        int bitPos = 0;
        int temp = flagValue;
        while (temp > 0) {
            int bitMask = 1 << bitPos;
            if ((flagValue & bitMask) != 0 && valueMap.containsKey(bitMask)) {
                result.add(valueMap.get(bitMask));
            }
            temp >>= 1;
            bitPos++;
        }

        // 处理 0 值枚举
        if (valueMap.containsKey(0)) {
            result.add(valueMap.get(0));
        }

        return result;
    }
}
