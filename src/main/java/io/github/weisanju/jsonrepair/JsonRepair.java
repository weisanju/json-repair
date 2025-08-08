/*
 * MIT License
 *
 * Copyright (c) 2024 weisanju
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package io.github.weisanju.jsonrepair;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Map;

/**
 * JSON修复工具主类
 * 提供修复JSON字符串的公共API
 */
public class JsonRepair {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    private JsonRepair() {
        // 工具类，不允许实例化
    }
    
    /**
     * 修复JSON字符串，返回修复后的字符串
     * @param jsonStr JSON字符串
     * @return 修复后的JSON字符串
     */
    public static String repairJson(String jsonStr) {
        Object result = repairJson(jsonStr, false, false, false);
        return result instanceof String ? (String) result : result.toString();
    }
    /**
     * 修复JSON字符串，返回修复后的字符串
     * @param jsonStr JSON字符串
     * @return 修复后的JSON字符串
     */
    public static String repairJson(String jsonStr, boolean streamStable) {
        Object result = repairJson(jsonStr, false, false, false,null,0,streamStable);
        return result instanceof String ? (String) result : result.toString();
    }
    
    /**
     * 修复JSON字符串
     * @param jsonStr JSON字符串
     * @param returnObjects 是否返回对象而不是字符串
     * @param skipJsonLoads 是否跳过JSON验证
     * @param logging 是否启用日志
     * @return 修复结果
     */
    public static Object repairJson(String jsonStr, boolean returnObjects, boolean skipJsonLoads, boolean logging) {
        return repairJson(jsonStr, returnObjects, skipJsonLoads, logging, null, 0, false);
    }
    
    /**
     * 修复JSON字符串（完整参数版本）
     * @param jsonStr JSON字符串
     * @param returnObjects 是否返回对象而不是字符串
     * @param skipJsonLoads 是否跳过JSON验证
     * @param logging 是否启用日志
     * @param jsonFd 文件读取器
     * @param chunkLength 块大小
     * @param streamStable 流稳定性
     * @return 修复结果
     */
    public static Object repairJson(String jsonStr, boolean returnObjects, boolean skipJsonLoads, 
                                   boolean logging, Reader jsonFd, int chunkLength, boolean streamStable) {
        
        if (!skipJsonLoads) {
            try {
                // 尝试使用标准JSON解析器
                if (jsonFd != null) {
                    Object result = objectMapper.readValue(jsonFd, Object.class);
                    if (returnObjects || logging) {
                        return result;
                    }
                    return objectMapper.writeValueAsString(result);
                } else {
                    Object result = objectMapper.readValue(jsonStr, Object.class);
                    if (returnObjects || logging) {
                        return result;
                    }
                    return objectMapper.writeValueAsString(result);
                }
            } catch (IOException e) {
                // JSON无效，需要修复
            }
        }
        
        // 使用自定义解析器修复JSON
        JSONParser parser = new JSONParser(jsonStr, jsonFd, logging, chunkLength, streamStable);
        Object parsedJson = parser.parse();
        
        if (returnObjects || logging) {
            if (logging && parsedJson instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> result = (Map<String, Object>) parsedJson;
                if (result.containsKey("log")) {
                    return parsedJson;
                }
            }
            return parsedJson;
        }
        
        // 避免返回空字符串
        if ("".equals(parsedJson)) {
            return "";
        }
        
        try {
            return objectMapper.writeValueAsString(parsedJson);
        } catch (JsonProcessingException e) {
            return parsedJson.toString();
        }
    }
    
    /**
     * 从字符串加载JSON（类似Python的loads）
     * @param jsonStr JSON字符串
     * @return 解析后的对象
     */
    public static Object loads(String jsonStr) {
        return loads(jsonStr, false, false, false);
    }
    
    /**
     * 从字符串加载JSON
     * @param jsonStr JSON字符串
     * @param skipJsonLoads 是否跳过JSON验证
     * @param logging 是否启用日志
     * @param streamStable 流稳定性
     * @return 解析后的对象
     */
    public static Object loads(String jsonStr, boolean skipJsonLoads, boolean logging, boolean streamStable) {
        Object result = repairJson(jsonStr, true, skipJsonLoads, logging, null, 0, streamStable);
        
        if (logging && result instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> resultMap = (Map<String, Object>) result;
            if (resultMap.containsKey("log")) {
                return result;
            }
        }
        
        return result;
    }
    
    /**
     * 从文件加载JSON（类似Python的load）
     * @param reader 文件读取器
     * @return 解析后的对象
     */
    public static Object load(Reader reader) {
        return load(reader, false, false, 0);
    }
    
    /**
     * 从文件加载JSON
     * @param reader 文件读取器
     * @param skipJsonLoads 是否跳过JSON验证
     * @param logging 是否启用日志
     * @param chunkLength 块大小
     * @return 解析后的对象
     */
    public static Object load(Reader reader, boolean skipJsonLoads, boolean logging, int chunkLength) {
        Object result = repairJson("", true, skipJsonLoads, logging, reader, chunkLength, false);
        
        if (logging && result instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> resultMap = (Map<String, Object>) result;
            if (resultMap.containsKey("log")) {
                return result;
            }
        }
        
        return result;
    }
    
    /**
     * 从文件加载JSON（类似Python的from_file）
     * @param filename 文件名
     * @return 解析后的对象
     */
    public static Object fromFile(String filename) {
        return fromFile(filename, false, false, 0);
    }
    
    /**
     * 从文件加载JSON
     * @param filename 文件名
     * @param skipJsonLoads 是否跳过JSON验证
     * @param logging 是否启用日志
     * @param chunkLength 块大小
     * @return 解析后的对象
     */
    public static Object fromFile(String filename, boolean skipJsonLoads, boolean logging, int chunkLength) {
        try (FileReader reader = new FileReader(new File(filename))) {
            return load(reader, skipJsonLoads, logging, chunkLength);
        } catch (IOException e) {
            throw new RuntimeException("无法读取文件: " + filename, e);
        }
    }
    
    /**
     * 将对象转换为JSON字符串
     * @param obj 要转换的对象
     * @return JSON字符串
     */
    public static String dumps(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("无法序列化对象", e);
        }
    }
    
    /**
     * 将对象转换为格式化的JSON字符串
     * @param obj 要转换的对象
     * @return 格式化的JSON字符串
     */
    public static String dumpsPretty(Object obj) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("无法序列化对象", e);
        }
    }
}
