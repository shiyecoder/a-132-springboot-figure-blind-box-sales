package com.blindbox.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期时间工具类
 * 提供全局统一的日期格式化与解析方法，避免各处重复编写日期处理逻辑
 */
public class DateUtils {

    /** 日期时间格式：年-月-日 时:分:秒 */
    private static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /** 日期格式：年-月-日 */
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    /**
     * 将日期对象格式化为"yyyy-MM-dd HH:mm:ss"字符串
     *
     * @param date 日期对象
     * @return 格式化后的日期时间字符串，若传入null则返回null
     */
    public static String formatDateTime(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_PATTERN);
        return sdf.format(date);
    }

    /**
     * 将日期对象格式化为"yyyy-MM-dd"字符串
     *
     * @param date 日期对象
     * @return 格式化后的日期字符串，若传入null则返回null
     */
    public static String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
        return sdf.format(date);
    }

    /**
     * 将"yyyy-MM-dd HH:mm:ss"格式的字符串解析为日期对象
     *
     * @param str 日期时间字符串
     * @return 解析后的日期对象，解析失败则返回null
     */
    public static Date parseDateTime(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_PATTERN);
            return sdf.parse(str);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 将"yyyy-MM-dd"格式的字符串解析为日期对象
     *
     * @param str 日期字符串
     * @return 解析后的日期对象，解析失败则返回null
     */
    public static Date parseDate(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
            return sdf.parse(str);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }
}
