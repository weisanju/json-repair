package io.github.weisanju.jsonrepair;

import java.util.List;
import java.util.Map;

/**
 * 对象比较器类
 * 用于比较JSON对象是否相同
 */
public class ObjectComparer {
    
    private ObjectComparer() {
        // 工具类，不允许实例化
    }
    
    /**
     * 检查两个对象是否相同
     * @param obj1 第一个对象
     * @param obj2 第二个对象
     * @return 是否相同
     */
    @SuppressWarnings("unchecked")
    public static boolean isSameObject(Object obj1, Object obj2) {
        if (obj1 == null && obj2 == null) {
            return true;
        }
        if (obj1 == null || obj2 == null) {
            return false;
        }
        
        if (obj1.getClass() != obj2.getClass()) {
            return false;
        }
        
        if (obj1 instanceof Map) {
            return isSameMap((Map<String, Object>) obj1, (Map<String, Object>) obj2);
        } else if (obj1 instanceof List) {
            return isSameList((List<Object>) obj1, (List<Object>) obj2);
        } else {
            return obj1.equals(obj2);
        }
    }
    
    /**
     * 比较两个Map是否相同
     */
    private static boolean isSameMap(Map<String, Object> map1, Map<String, Object> map2) {
        if (map1.size() != map2.size()) {
            return false;
        }
        
        for (Map.Entry<String, Object> entry : map1.entrySet()) {
            String key = entry.getKey();
            Object value1 = entry.getValue();
            Object value2 = map2.get(key);
            
            if (!isSameObject(value1, value2)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 比较两个List是否相同
     */
    private static boolean isSameList(List<Object> list1, List<Object> list2) {
        if (list1.size() != list2.size()) {
            return false;
        }
        
        for (int i = 0; i < list1.size(); i++) {
            if (!isSameObject(list1.get(i), list2.get(i))) {
                return false;
            }
        }
        
        return true;
    }
}
