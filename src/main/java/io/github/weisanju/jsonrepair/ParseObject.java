package io.github.weisanju.jsonrepair;

import java.util.HashMap;
import java.util.Map;

/**
 * 对象解析器类
 * 用于解析JSON中的对象
 */
public class ParseObject {
    
    private ParseObject() {
        // 工具类，不允许实例化
    }
    
    /**
     * 解析对象
     * @param parser JSON解析器
     * @return 解析结果
     */
    public static Map<String, Object> parseObject(JSONParser parser) {
        Map<String, Object> object = new HashMap<>();
        
        // 跳过 {
        parser.incrementIndex(1);
        parser.skipWhitespaces();
        
        String charAt = parser.getCharAt();
        if (charAt == null) {
            parser.log("对象解析遇到文件结尾");
            return object;
        }
        
        // 处理空对象
        if (charAt.equals("}")) {
            parser.incrementIndex(1);
            return object;
        }
        
        // 解析对象成员
        while (true) {
            // 跳过空白字符
            parser.skipWhitespaces();
            
            // 检查是否是注释
            String commentChar = parser.getCharAt();
            if ("#".equals(commentChar) || "/".equals(commentChar)) {
                ParseComment.parseComment(parser);
                // 跳过注释后的空白字符
                parser.skipWhitespaces();
                continue;
            }
            
            // 设置上下文为对象键
            parser.context.set(JsonContext.ContextValues.OBJECT_KEY);
            
            // 解析键
            Object key = parser.parseString();
            if ("".equals(key)) {
                parser.log("对象键解析失败");
                break;
            }
            
            String keyStr = key.toString();
            
            // 跳过空白字符
            parser.skipWhitespaces();
            
            // 检查冒号
            charAt = parser.getCharAt();
            if (charAt == null) {
                parser.log("对象解析遇到文件结尾");
                break;
            }
            
            if (!charAt.equals(":")) {
                parser.log("对象键值对缺少冒号，尝试修复");
                // 尝试查找冒号
                int colonPos = parser.skipToCharacter(":", 0);
                if (colonPos > 0) {
                    parser.incrementIndex(colonPos);
                } else {
                    // 没有找到冒号，跳过这个键值对
                    break;
                }
            } else {
                parser.incrementIndex(1);
            }
            
            // 跳过空白字符
            parser.skipWhitespaces();
            
            // 设置上下文为对象值
            parser.context.set(JsonContext.ContextValues.OBJECT_VALUE);
            
            // 解析值
            Object value = parser.parseJson();
            if (!"".equals(value)) {
                object.put(keyStr, value);
            }
            
            // 重置上下文
            parser.context.reset();
            
            // 跳过空白字符
            parser.skipWhitespaces();
            
            // 检查是否是注释
            commentChar = parser.getCharAt();
            if ("#".equals(commentChar) || "/".equals(commentChar)) {
                ParseComment.parseComment(parser);
                // 跳过注释后的空白字符
                parser.skipWhitespaces();
            }
            
            charAt = parser.getCharAt();
            if (charAt == null) {
                parser.log("对象解析遇到文件结尾，自动添加结束括号");
                break;
            }
            
            if (charAt.equals("}")) {
                parser.incrementIndex(1);
                break;
            } else if (charAt.equals(",")) {
                parser.incrementIndex(1);
                // 检查是否有尾随逗号
                parser.skipWhitespaces();
                String nextChar = parser.getCharAt();
                if (nextChar != null && nextChar.equals("}")) {
                    parser.incrementIndex(1);
                    break;
                }
            } else {
                // 缺少逗号或结束括号，尝试修复
                parser.log("对象解析中缺少逗号或结束括号，尝试修复");
                if (charAt.equals("}") || charAt.equals("]")) {
                    // 可能是缺少逗号
                    parser.log("在对象成员之间添加逗号");
                } else {
                    // 可能是缺少结束括号
                    parser.log("为对象添加结束括号");
                    break;
                }
            }
        }
        
        return object;
    }
}
