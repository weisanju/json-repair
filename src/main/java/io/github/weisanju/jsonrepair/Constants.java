package io.github.weisanju.jsonrepair;

import java.util.Arrays;
import java.util.List;

/**
 * 常量定义类
 */
public class Constants {
    /**
     * JSON返回类型
     */
    public static final List<String> STRING_DELIMITERS = Arrays.asList("\"", "'", "\u201C", "\u201D");
    
    private Constants() {
        // 工具类，不允许实例化
    }
}
