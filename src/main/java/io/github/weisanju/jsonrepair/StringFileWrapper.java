package io.github.weisanju.jsonrepair;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/**
 * 字符串文件包装器类
 * 用于处理文件输入，将文件内容分块读取
 */
public class StringFileWrapper {
    private List<String> chunks;
    private int currentChunkIndex;
    private int currentCharIndex;
    private BufferedReader reader;
    private int chunkLength;
    private boolean endOfFile;
    
    public StringFileWrapper(Reader reader, int chunkLength) {
        this.reader = new BufferedReader(reader);
        this.chunkLength = chunkLength > 0 ? chunkLength : 1024 * 1024; // 默认1MB
        this.chunks = new ArrayList<>();
        this.currentChunkIndex = 0;
        this.currentCharIndex = 0;
        this.endOfFile = false;
    }
    
    /**
     * 获取指定位置的字符
     * @param offset 偏移量
     * @return 字符，如果超出范围返回null
     */
    public String getCharAt(int offset) {
        int targetIndex = currentCharIndex + offset;
        int chunkIndex = targetIndex / chunkLength;
        int charIndex = targetIndex % chunkLength;
        
        // 确保有足够的块
        while (chunkIndex >= chunks.size() && !endOfFile) {
            loadNextChunk();
        }
        
        if (chunkIndex >= chunks.size()) {
            return null;
        }
        
        String chunk = chunks.get(chunkIndex);
        if (charIndex >= chunk.length()) {
            return null;
        }
        
        return String.valueOf(chunk.charAt(charIndex));
    }
    
    /**
     * 获取当前位置的字符
     * @return 字符
     */
    public String getCharAt() {
        return getCharAt(0);
    }
    
    /**
     * 加载下一个块
     */
    private void loadNextChunk() {
        try {
            char[] buffer = new char[chunkLength];
            int bytesRead = reader.read(buffer);
            if (bytesRead == -1) {
                endOfFile = true;
                return;
            }
            chunks.add(new String(buffer, 0, bytesRead));
        } catch (IOException e) {
            endOfFile = true;
        }
    }
    
    /**
     * 获取总长度
     * @return 总长度
     */
    public int length() {
        int totalLength = 0;
        for (String chunk : chunks) {
            totalLength += chunk.length();
        }
        return totalLength;
    }
    
    /**
     * 设置当前索引
     * @param index 索引
     */
    public void setIndex(int index) {
        this.currentCharIndex = index;
    }
    
    /**
     * 获取当前索引
     * @return 当前索引
     */
    public int getIndex() {
        return currentCharIndex;
    }
    
    /**
     * 增加索引
     * @param increment 增量
     */
    public void incrementIndex(int increment) {
        this.currentCharIndex += increment;
    }
    
    /**
     * 关闭资源
     */
    public void close() {
        try {
            if (reader != null) {
                reader.close();
            }
        } catch (IOException e) {
            // 忽略关闭异常
        }
    }
}
