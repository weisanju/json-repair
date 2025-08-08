package io.github.weisanju.jsonrepair;

/**
 * 布尔值和null解析器类
 * 用于解析JSON中的true、false和null
 */
public class ParseBooleanOrNull {
    
    private ParseBooleanOrNull() {
        // 工具类，不允许实例化
    }
    
    /**
     * 解析布尔值或null
     * @param parser JSON解析器
     * @return 解析结果
     */
    public static Object parseBooleanOrNull(JSONParser parser) {
        String charAt = parser.getCharAt();
        
        if ("t".equals(charAt)) {
            // 尝试解析true
            if (isMatch(parser, "true")) {
                return Boolean.TRUE;
            }
        } else if ("f".equals(charAt)) {
            // 尝试解析false
            if (isMatch(parser, "false")) {
                return Boolean.FALSE;
            }
        } else if ("n".equals(charAt)) {
            // 尝试解析null
            if (isMatch(parser, "null")) {
                return null;
            }
        }
        
        return "";
    }
    
    /**
     * 检查是否匹配指定字符串
     * @param parser JSON解析器
     * @param target 目标字符串
     * @return 是否匹配
     */
    private static boolean isMatch(JSONParser parser, String target) {
        for (int i = 0; i < target.length(); i++) {
            String charAt = parser.getCharAt(i);
            if (charAt == null || !charAt.equals(String.valueOf(target.charAt(i)))) {
                return false;
            }
        }
        
        // 检查下一个字符是否为有效的终止符
        String nextChar = parser.getCharAt(target.length());
        if (nextChar != null && !isValidTerminator(nextChar)) {
            return false;
        }
        
        // 移动索引
        parser.incrementIndex(target.length());
        return true;
    }
    
    /**
     * 检查是否为有效的终止符
     * @param charAt 字符
     * @return 是否为有效终止符
     */
    private static boolean isValidTerminator(String charAt) {
        return charAt.equals(",") || charAt.equals("}") || charAt.equals("]") || 
               charAt.equals(":") || Character.isWhitespace(charAt.charAt(0));
    }
}
