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

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON解析器主类
 * 负责解析和修复JSON字符串
 */
public class JSONParser {
    private Object jsonStr;
    private int index;
    protected JsonContext context;
    private boolean logging;
    private List<Map<String, String>> logger;
    protected boolean streamStable;
    
    public JSONParser(String jsonStr, Reader jsonFd, Boolean logging, int jsonFdChunkLength, boolean streamStable) {
        this.streamStable = streamStable;
        this.index = 0;
        this.context = new JsonContext();
        this.logging = logging != null && logging;
        
        if (jsonFd != null) {
            this.jsonStr = new StringFileWrapper(jsonFd, jsonFdChunkLength);
        } else {
            this.jsonStr = jsonStr;
        }
        
        if (this.logging) {
            this.logger = new ArrayList<>();
        }
    }
    
    /**
     * 解析JSON
     * @return 解析结果
     */
    public Object parse() {
        Object json = parseJson();
        
        if (getLength() > 0 && index < getLength()) {
            log("解析器提前返回，检查是否有更多JSON元素");
            List<Object> jsonList = new ArrayList<>();
            jsonList.add(json);
            
            // 保存当前位置，以便在解析失败时回退
            int originalIndex = index;
            boolean hasValidElements = false;
            
            while (index < getLength()) {
                int beforeParseIndex = index;
                Object j = parseJson();
                if (!"".equals(j)) {
                    if (ObjectComparer.isSameObject(jsonList.get(jsonList.size() - 1), j)) {
                        // 替换最后一个条目，因为新条目似乎是更新
                        jsonList.remove(jsonList.size() - 1);
                    }
                    jsonList.add(j);
                    hasValidElements = true;
                } else {
                    // 解析失败，检查是否是因为不完整的JSON结构
                    // 如果解析后索引没有移动，说明遇到了无效字符
                    if (index == beforeParseIndex) {
                        log("遇到无效字符，停止解析剩余内容");
                        break;
                    }
                    // 这是无效的，移动索引
                    index++;
                }
            }
            
            // 如果没有找到有效的额外元素，回退到原始结果
            if (!hasValidElements) {
                log("没有找到有效的额外元素，回退到原始解析结果");
                index = originalIndex;
                json = jsonList.get(0);
            } else if (jsonList.size() == 1) {
                log("没有更多元素，返回元素而不是数组");
                json = jsonList.get(0);
            } else {
                json = jsonList;
            }
        }
        
        if (logging) {
            Map<String, Object> result = new HashMap<>();
            result.put("data", json);
            result.put("log", logger);
            return result;
        }
        
        return json;
    }
    
    /**
     * 解析JSON元素
     * @return 解析结果
     */
    protected Object parseJson() {
        skipWhitespaces();
        
        String charAt = getCharAt();
        if (charAt == null) {
            return "";
        }
        
        switch (charAt) {
            case "{":
                return parseObject();
            case "[":
                return parseArray();
            case "\"":
            case "'":
            case "\u201C":
            case "\u201D":
                return parseString();
            case "t":
            case "f":
            case "n":
                return parseBooleanOrNull();
            case "-":
            case "0":
            case "1":
            case "2":
            case "3":
            case "4":
            case "5":
            case "6":
            case "7":
            case "8":
            case "9":
                return ParseNumber.parseNumber(this);
            default:
                // 尝试解析为字符串
                return parseString();
        }
    }
    
    /**
     * 获取指定位置的字符
     * @param count 偏移量
     * @return 字符
     */
    public String getCharAt(int count) {
        if (jsonStr instanceof String) {
            String str = (String) jsonStr;
            int pos = index + count;
            if (pos >= 0 && pos < str.length()) {
                return String.valueOf(str.charAt(pos));
            }
        } else if (jsonStr instanceof StringFileWrapper) {
            return ((StringFileWrapper) jsonStr).getCharAt(count);
        }
        return null;
    }
    
    /**
     * 获取当前位置的字符
     * @return 字符
     */
    public String getCharAt() {
        return getCharAt(0);
    }
    
    /**
     * 跳过空白字符
     * @param idx 起始索引
     * @param moveMainIndex 是否移动主索引
     * @return 跳过的字符数
     */
    public int skipWhitespacesAt(int idx, boolean moveMainIndex) {
        int skipped = 0;
        String charAt = getCharAt(idx);
        
        while (charAt != null && Character.isWhitespace(charAt.charAt(0))) {
            skipped++;
            idx++;
            charAt = getCharAt(idx);
        }
        
        if (moveMainIndex) {
            index += skipped;
        }
        
        return skipped;
    }
    
    /**
     * 跳过当前位置的空白字符
     */
    public void skipWhitespaces() {
        skipWhitespacesAt(0, true);
    }
    
    /**
     * 跳转到指定字符
     * @param character 目标字符
     * @param idx 起始索引
     * @return 跳过的字符数
     */
    public int skipToCharacter(String character, int idx) {
        int skipped = 0;
        String charAt = getCharAt(idx);
        
        while (charAt != null && !character.equals(charAt)) {
            skipped++;
            idx++;
            charAt = getCharAt(idx);
        }
        
        return skipped;
    }
    
    /**
     * 增加索引
     * @param increment 增量
     */
    public void incrementIndex(int increment) {
        index += increment;
    }
    
    /**
     * 获取总长度
     * @return 总长度
     */
    public int getLength() {
        if (jsonStr instanceof String) {
            return ((String) jsonStr).length();
        } else if (jsonStr instanceof StringFileWrapper) {
            return ((StringFileWrapper) jsonStr).length();
        }
        return 0;
    }
    
    /**
     * 记录日志
     * @param text 日志文本
     */
    public void log(String text) {
        if (logging) {
            Map<String, String> logEntry = new HashMap<>();
            logEntry.put("message", text);
            logger.add(logEntry);
        }
    }
    
    /**
     * 解析对象
     * @return 解析结果
     */
    public Map<String, Object> parseObject() {
        return ParseObject.parseObject(this);
    }
    
    /**
     * 解析数组
     * @return 解析结果
     */
    public List<Object> parseArray() {
        return ParseArray.parseArray(this);
    }
    
    /**
     * 解析字符串
     * @return 解析结果
     */
    public Object parseString() {
        return ParseString.parseString(this);
    }
    
    /**
     * 解析布尔值或null
     * @return 解析结果
     */
    public Object parseBooleanOrNull() {
        return ParseBooleanOrNull.parseBooleanOrNull(this);
    }
    
    /**
     * 解析注释
     * @return 解析结果
     */
    public Object parseComment() {
        return ParseComment.parseComment(this);
    }
}
