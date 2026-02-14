package com.prs.common;

/**
 * XSS 防护工具类 — 对用户输入进行 HTML 转义
 */
public class XssUtils {

    private XssUtils() {}

    /**
     * 转义 HTML 特殊字符，防止 XSS 攻击
     */
    public static String escape(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        StringBuilder sb = new StringBuilder(input.length() + 16);
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '&'  -> sb.append("&amp;");
                case '<'  -> sb.append("&lt;");
                case '>'  -> sb.append("&gt;");
                case '"'  -> sb.append("&quot;");
                case '\'' -> sb.append("&#x27;");
                case '/'  -> sb.append("&#x2F;");
                default   -> sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * 清理字符串中的 HTML 标签（保留纯文本）
     */
    public static String stripTags(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        return input.replaceAll("<[^>]*>", "");
    }
}
