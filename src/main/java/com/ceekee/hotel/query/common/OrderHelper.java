package com.ceekee.hotel.query.common;


import com.ceekee.hotel.query.service.IPublicConfigureApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 订单助手类
 */
@Component
@RequiredArgsConstructor
public class OrderHelper {

    private final IPublicConfigureApiService publicConfigureApiService;


    /**
     * 判断是否是测试单
     *
     * @param customerNames 客户名称列表
     * @return 是否是测试单
     */
    public boolean isTester(Iterable<String> customerNames) {
        try {
            boolean isTest = false;
            String keyWord = publicConfigureApiService.getConfigValueByKey("TestKeyWords");
            if (keyWord == null || keyWord.isEmpty()) {
                return isTest;
            }
            String[] keyWords = keyWord.split("[,，]");
            List<String> keyWordList = new ArrayList<>();
            for (String word : keyWords) {
                if (!word.trim().isEmpty()) {
                    keyWordList.add(word.trim().toLowerCase());
                }
            }

            for (String item : customerNames) {
                if (item != null) {
                    String[] itemNames = item.split("/");
                    for (String itemName : itemNames) {
                        boolean isContains = keyWordList.contains(itemName.trim().toLowerCase());
                        if (isContains) return true;
                    }
                }
            }
            return false;
        } catch (Exception ex) {
            // LoggerUtil.SaveErrorInfos(nameof(OrderHelper), ex, description: "判断是否是测试单发生异常");
            return false;
        }
    }

    /**
     * 过滤SQL
     *
     * @param inputStr 输入字符串
     * @param isFilterStr 是否过滤字符串
     * @return 过滤后的字符串
     */
    public static String filterSql(String inputStr, boolean isFilterStr) {
        if (inputStr == null || inputStr.isEmpty())
            return "";

        if (isFilterStr)
            inputStr = filterSpecialCharacters(inputStr);

        Pattern pattern = Pattern.compile("declare|insert|into|select|delete|alter|drop|truncate|update|exec",
                Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(inputStr);
        return matcher.replaceAll("");
    }

    /**
     * 过滤特殊字符
     *
     * @param inputStr 输入字符串
     * @return 过滤后的字符串
     */
    public static String filterSpecialCharacters(String inputStr) {
        if (inputStr == null || inputStr.isEmpty())
            return "";

        Pattern pattern = Pattern.compile("[()（）《》\\[\\]<>{}\\uFF0C,\\u3001\\uFF1F\\uFF01\\uFF0E\\u3002\\u2014/\\\\\\u201C\\u201D'~@#$\\uFFE5%^&*\\s+\\uFF0B]",
                Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(inputStr);
        return matcher.replaceAll("").trim();
    }

    /**
     * 判断是否是凌晨房
     *
     * @param checkinDate 入住日期
     * @param createOrderDate 创建订单日期
     * @param checkoutDate 离店日期
     * @return 是否是凌晨房
     */
    public static boolean isLateNightRoom(LocalDateTime checkinDate, LocalDateTime createOrderDate, LocalDateTime checkoutDate) {
        LocalDateTime createDate = createOrderDate.toLocalDate().atStartOfDay();
        return checkinDate.plusDays(1).equals(createDate) && createOrderDate.getHour() < 6;
    }
}