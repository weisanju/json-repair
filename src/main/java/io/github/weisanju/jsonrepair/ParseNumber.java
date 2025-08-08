package io.github.weisanju.jsonrepair;

/**
 * 数字解析器类
 * 用于解析JSON中的数字
 */
public class ParseNumber {
    
    private ParseNumber() {
        // 工具类，不允许实例化
    }
    
    /**
     * 解析数字
     * @param parser JSON解析器
     * @return 解析结果
     */
    public static Object parseNumber(JSONParser parser) {
        StringBuilder numberStr = new StringBuilder();
        String charAt = parser.getCharAt();
        
        // 处理负号
        if ("-".equals(charAt)) {
            numberStr.append(charAt);
            parser.incrementIndex(1);
            charAt = parser.getCharAt();
        }
        
        // 处理整数部分
        while (charAt != null && Character.isDigit(charAt.charAt(0))) {
            numberStr.append(charAt);
            parser.incrementIndex(1);
            charAt = parser.getCharAt();
        }
        
        // 处理小数点
        if (".".equals(charAt)) {
            numberStr.append(charAt);
            parser.incrementIndex(1);
            charAt = parser.getCharAt();
            
            // 小数点后必须有数字
            if (charAt != null && Character.isDigit(charAt.charAt(0))) {
                while (charAt != null && Character.isDigit(charAt.charAt(0))) {
                    numberStr.append(charAt);
                    parser.incrementIndex(1);
                    charAt = parser.getCharAt();
                }
            } else {
                // 小数点后没有数字，移除小数点
                numberStr.setLength(numberStr.length() - 1);
                parser.incrementIndex(-1);
            }
        }
        
        // 处理科学计数法
        if ("e".equalsIgnoreCase(charAt)) {
            numberStr.append(charAt);
            parser.incrementIndex(1);
            charAt = parser.getCharAt();
            
            // 处理指数的符号
            if ("+".equals(charAt) || "-".equals(charAt)) {
                numberStr.append(charAt);
                parser.incrementIndex(1);
                charAt = parser.getCharAt();
            }
            
            // 处理指数部分
            if (charAt != null && Character.isDigit(charAt.charAt(0))) {
                while (charAt != null && Character.isDigit(charAt.charAt(0))) {
                    numberStr.append(charAt);
                    parser.incrementIndex(1);
                    charAt = parser.getCharAt();
                }
            } else {
                // 指数部分无效，移除e
                numberStr.setLength(numberStr.length() - 1);
                parser.incrementIndex(-1);
            }
        }
        
        String result = numberStr.toString();
        if (result.isEmpty()) {
            return "";
        }
        
        try {
            // 尝试解析为整数
            if (result.contains(".") || result.contains("e") || result.contains("E")) {
                return Double.parseDouble(result);
            } else {
                long longValue = Long.parseLong(result);
                // 如果整数在int范围内，返回int
                if (longValue >= Integer.MIN_VALUE && longValue <= Integer.MAX_VALUE) {
                    return (int) longValue;
                }
                return longValue;
            }
        } catch (NumberFormatException e) {
            parser.log("解析数字失败: " + result);
            return "";
        }
    }
}
