package com.zo.platform.starter.office.excel.util;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author zhoump
 * @date 2026/12/3
 * @purpose Jxls模板自定义工具类
 * 模板中调用：${utils.方法名(参数)}
 */
public class JxlsTools {

    private static final SimpleDateFormat SDF_DATE = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat SDF_DATETIME = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private static final DecimalFormat DF_2 = new DecimalFormat("#0.00");

    /**
     * 判断字符串是否为空（null或者空白串）
     * @param str 入参
     * @return true 空
     */
    public boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * 判断字符串非空
     */
    public boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    /**
     * 日期格式化 yyyy-MM-dd
     * @param date 日期
     * @return 格式化字符串，null返回空串
     */
    public String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        return SDF_DATE.format(date);
    }

    /**
     * 日期时间格式化 yyyy-MM-dd HH:mm:ss
     */
    public String formatDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return SDF_DATETIME.format(date);
    }

    /**
     * 数字保留2位小数
     */
    public String formatDecimal(Number num) {
        if (num == null) {
            return "";
        }
        return DF_2.format(num);
    }

    /**
     * 字符串截取
     * @param str 原串
     * @param beginIndex 起始下标
     * @param endIndex 结束下标，传-1代表截取到末尾
     */
    public String subStr(String str, int beginIndex, int endIndex) {
        if (isEmpty(str)) {
            return "";
        }
        if (beginIndex < 0) {
            beginIndex = 0;
        }
        if (endIndex == -1 || endIndex > str.length()) {
            endIndex = str.length();
        }
        return str.substring(beginIndex, endIndex);
    }

    /**
     * 字典翻译示例：状态码转文字
     * 你可以按需扩展，也可以改成传入Map做通用翻译
     */
    public String getStatusText(Integer status) {
        if (status == null) {
            return "";
        }
        if (status == 0) {
            return "禁用";
        } else if (status == 1) {
            return "启用";
        }
        return "未知";
    }

    /**
     * 相等判断（模板里jx:if也可以直接用==，但包装类容易空指针，封装一层更稳）
     */
    public boolean eq(Object a, Object b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.equals(b);
    }

    /**
     * 拼接字符串
     */
    public String concat(String s1, String s2) {
        if (s1 == null) s1 = "";
        if (s2 == null) s2 = "";
        return s1 + s2;
    }

    /* demo
     * // 单元格取值
     * ${utils.formatDate(e.joinDate)}
     * ${utils.getStatusText(e.status)}
     * ${utils.subStr(e.name,0,2)}
     *
     * // jx:if 判断示例
     * jx:if(condition="utils.isNotEmpty(e.phone)", lastCell="D2", areas=["D2:D100"])
     * jx:if(condition="utils.eq(e.sex,1)", lastCell="E2", areas=["E2:E100"])
     */
}
