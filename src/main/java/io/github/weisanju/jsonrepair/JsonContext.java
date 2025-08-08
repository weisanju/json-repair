package io.github.weisanju.jsonrepair;

import java.util.ArrayList;
import java.util.List;

/**
 * JSON解析上下文类
 * 用于管理解析过程中的上下文状态
 */
public class JsonContext {
    
    /**
     * 上下文值枚举
     */
    public enum ContextValues {
        OBJECT_KEY,
        OBJECT_VALUE,
        ARRAY
    }
    
    private List<ContextValues> context;
    private ContextValues current;
    private boolean empty;
    
    public JsonContext() {
        this.context = new ArrayList<>();
        this.current = null;
        this.empty = true;
    }
    
    /**
     * 设置新的上下文值
     * @param value 要添加的上下文值
     */
    public void set(ContextValues value) {
        context.add(value);
        current = value;
        empty = false;
    }
    
    /**
     * 重置上下文，移除最近的上下文值
     */
    public void reset() {
        try {
            context.remove(context.size() - 1);
            current = context.get(context.size() - 1);
        } catch (IndexOutOfBoundsException e) {
            current = null;
            empty = true;
        }
    }
    
    /**
     * 获取当前上下文值
     * @return 当前上下文值
     */
    public ContextValues getCurrent() {
        return current;
    }
    
    /**
     * 检查是否为空
     * @return 是否为空
     */
    public boolean isEmpty() {
        return empty;
    }
}
