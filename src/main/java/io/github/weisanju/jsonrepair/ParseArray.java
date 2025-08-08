package io.github.weisanju.jsonrepair;

import java.util.ArrayList;
import java.util.List;

/**
 * 数组解析器类
 * 用于解析JSON中的数组
 */
public class ParseArray {
    
    private ParseArray() {
        // 工具类，不允许实例化
    }
    
    /**
     * 解析数组
     * @param parser JSON解析器
     * @return 解析结果
     */
    public static List<Object> parseArray(JSONParser parser) {
        List<Object> array = new ArrayList<>();
        
        // 设置上下文
        parser.context.set(JsonContext.ContextValues.ARRAY);
        
        // 跳过 [
        parser.incrementIndex(1);
        parser.skipWhitespaces();
        
        String charAt = parser.getCharAt();
        if (charAt == null) {
            parser.log("数组解析遇到文件结尾");
            parser.context.reset();
            return array;
        }
        
        // 处理空数组
        if (charAt.equals("]")) {
            parser.incrementIndex(1);
            parser.context.reset();
            return array;
        }
        
        // 解析数组元素
        while (true) {
            // 跳过空白字符
            parser.skipWhitespaces();
            
            // 解析元素
            Object element = parser.parseJson();
            if (!"".equals(element)) {
                array.add(element);
            }
            
            // 跳过空白字符
            parser.skipWhitespaces();
            
            charAt = parser.getCharAt();
            if (charAt == null) {
                parser.log("数组解析遇到文件结尾，自动添加结束括号");
                break;
            }
            
            if (charAt.equals("]")) {
                parser.incrementIndex(1);
                break;
            } else if (charAt.equals(",")) {
                parser.incrementIndex(1);
                // 检查是否有尾随逗号
                parser.skipWhitespaces();
                String nextChar = parser.getCharAt();
                if (nextChar != null && nextChar.equals("]")) {
                    parser.incrementIndex(1);
                    break;
                }
            } else {
                // 缺少逗号或结束括号，尝试修复
                parser.log("数组解析中缺少逗号或结束括号，尝试修复");
                if (charAt.equals("}") || charAt.equals("]")) {
                    // 可能是缺少逗号
                    parser.log("在数组元素之间添加逗号");
                } else {
                    // 可能是缺少结束括号
                    parser.log("为数组添加结束括号");
                    break;
                }
            }
        }
        
        // 重置上下文
        parser.context.reset();
        return array;
    }
}
