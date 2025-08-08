package io.github.weisanju.jsonrepair;

/**
 * 注释解析器类
 * 用于解析JSON中的注释（虽然标准JSON不支持注释，但这里用于修复）
 */
public class ParseComment {
    
    private ParseComment() {
        // 工具类，不允许实例化
    }
    
    /**
     * 解析注释
     * @param parser JSON解析器
     * @return 解析结果
     */
    public static Object parseComment(JSONParser parser) {
        String charAt = parser.getCharAt();
        
        if ("#".equals(charAt)) {
            // 单行注释 #
            return parseSingleLineComment(parser);
        } else if ("/".equals(charAt)) {
            String nextChar = parser.getCharAt(1);
            if ("/".equals(nextChar)) {
                // 单行注释 //
                parser.incrementIndex(1);
                return parseSingleLineComment(parser);
            } else if ("*".equals(nextChar)) {
                // 多行注释 /* */
                parser.incrementIndex(1);
                return parseMultiLineComment(parser);
            }
        }
        
        return "";
    }
    
    /**
     * 解析单行注释
     * @param parser JSON解析器
     * @return 解析结果
     */
    private static Object parseSingleLineComment(JSONParser parser) {
        parser.incrementIndex(1); // 跳过注释符号
        
        // 跳过到行尾
        while (true) {
            String charAt = parser.getCharAt();
            if (charAt == null || charAt.equals("\n") || charAt.equals("\r")) {
                break;
            }
            parser.incrementIndex(1);
        }
        
        // 跳过换行符
        String charAt = parser.getCharAt();
        if (charAt != null && (charAt.equals("\n") || charAt.equals("\r"))) {
            parser.incrementIndex(1);
            // 处理\r\n
            if (charAt.equals("\r") && "\n".equals(parser.getCharAt())) {
                parser.incrementIndex(1);
            }
        }
        
        return "";
    }
    
    /**
     * 解析多行注释
     * @param parser JSON解析器
     * @return 解析结果
     */
    private static Object parseMultiLineComment(JSONParser parser) {
        parser.incrementIndex(1); // 跳过 *
        
        // 查找 */
        while (true) {
            String charAt = parser.getCharAt();
            if (charAt == null) {
                // 注释没有正确结束，但继续解析
                parser.log("多行注释没有正确结束");
                break;
            }
            
            if ("*".equals(charAt)) {
                String nextChar = parser.getCharAt(1);
                if ("/".equals(nextChar)) {
                    parser.incrementIndex(2); // 跳过 */
                    break;
                }
            }
            
            parser.incrementIndex(1);
        }
        
        return "";
    }
}
