# JSON Repair Java

这是Python版本json-repair的Java实现，提供了修复无效JSON字符串的功能。

**注意**: 这是一个独立的Java项目仓库，与父目录的Python版本完全分离。

## 项目结构

```
json_repair_java/
├── src/
│   ├── main/java/com/weisanju/jsonrepair/
│   │   ├── JsonRepair.java          # 主API类
│   │   ├── JSONParser.java          # JSON解析器
│   │   ├── JsonContext.java         # 上下文管理
│   │   ├── ParseArray.java          # 数组解析
│   │   ├── ParseObject.java         # 对象解析
│   │   ├── ParseString.java         # 字符串解析
│   │   ├── ParseNumber.java         # 数字解析
│   │   ├── ParseBooleanOrNull.java  # 布尔值和null解析
│   │   ├── ParseComment.java        # 注释解析
│   │   ├── ObjectComparer.java      # 对象比较器
│   │   ├── StringFileWrapper.java   # 文件包装器
│   │   └── Constants.java           # 常量定义
│   └── test/java/com/weisanju/jsonrepair/
│       └── JsonRepairTest.java      # 测试类
├── pom.xml                          # Maven配置
├── .gitignore                       # Git忽略文件
└── README.md                        # 项目说明
```

## 功能特性

- 修复缺少引号的JSON键
- 修复缺少结束括号的JSON
- 修复缺少逗号的JSON
- 支持单引号字符串
- 支持尾随逗号
- 支持JSON注释（// 和 /* */）
- 支持Unicode转义序列
- 支持流式JSON修复
- 提供详细的修复日志

## 安装

### Maven依赖

```xml
<dependency>
    <groupId>test</groupId>
    <artifactId>json_repair_java</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 依赖项

- Java 8+
- Jackson 2.15.2+

## 使用方法

### 基本用法

```java
import com.weisanju.jsonrepair.JsonRepair;

// 修复JSON字符串
String invalidJson = "{name: \"John\", age: 30}";
        String repairedJson = JsonRepair.repairJson(invalidJson);
System.out.

        println(repairedJson);
// 输出: {"name":"John","age":30}
```

### 解析为对象

```java
// 解析为Java对象
Object obj = JsonRepair.loads(invalidJson);
if (obj instanceof Map) {
    Map<String, Object> map = (Map<String, Object>) obj;
    System.out.println("name: " + map.get("name"));
    System.out.println("age: " + map.get("age"));
}
```

### 从文件加载

```java
// 从文件加载JSON
Object obj = JsonRepair.fromFile("data.json");

// 从Reader加载JSON
try (FileReader reader = new FileReader("data.json")) {
    Object obj = JsonRepair.load(reader);
}
```

### 启用日志

```java
// 启用修复日志
Object result = JsonRepair.loads(invalidJson, false, true, false);
if (result instanceof Map) {
    Map<String, Object> resultMap = (Map<String, Object>) result;
    if (resultMap.containsKey("log")) {
        List<Map<String, String>> logs = (List<Map<String, String>>) resultMap.get("log");
        for (Map<String, String> log : logs) {
            System.out.println("修复日志: " + log.get("message"));
        }
    }
}
```

### 高级用法

```java
// 跳过JSON验证，直接进行修复
String repaired = JsonRepair.repairJson(invalidJson, false, true, false);

// 启用流稳定性（用于流式JSON）
Object result = JsonRepair.loads(invalidJson, false, false, true);

// 指定块大小（用于大文件）
Object result = JsonRepair.fromFile("large.json", false, false, 1024 * 1024);
```

## API参考

### JsonRepair类

#### 静态方法

- `repairJson(String jsonStr)` - 修复JSON字符串，返回修复后的字符串
- `repairJson(String jsonStr, boolean returnObjects, boolean skipJsonLoads, boolean logging)` - 完整参数版本
- `loads(String jsonStr)` - 从字符串加载JSON对象
- `loads(String jsonStr, boolean skipJsonLoads, boolean logging, boolean streamStable)` - 完整参数版本
- `load(Reader reader)` - 从Reader加载JSON对象
- `load(Reader reader, boolean skipJsonLoads, boolean logging, int chunkLength)` - 完整参数版本
- `fromFile(String filename)` - 从文件加载JSON对象
- `fromFile(String filename, boolean skipJsonLoads, boolean logging, int chunkLength)` - 完整参数版本
- `dumps(Object obj)` - 将对象转换为JSON字符串
- `dumpsPretty(Object obj)` - 将对象转换为格式化的JSON字符串

## 支持的修复场景

### 1. 缺少引号的键
```json
{name: "John", age: 30}
```
修复为：
```json
{"name":"John","age":30}
```

### 2. 缺少结束括号
```json
{"name": "John", "age": 30
```
修复为：
```json
{"name":"John","age":30}
```

### 3. 缺少逗号
```json
{"name": "John" "age": 30}
```
修复为：
```json
{"name":"John","age":30}
```

### 4. 单引号
```json
{'name': 'John', 'age': 30}
```
修复为：
```json
{"name":"John","age":30}
```

### 5. 尾随逗号
```json
{"name": "John", "age": 30,}
```
修复为：
```json
{"name":"John","age":30}
```

### 6. 注释
```json
{"name": "John", // 这是注释
"age": 30}
```
修复为：
```json
{"name":"John","age":30}
```

### 7. Unicode转义
```json
{"message": "Hello\u4e16\u754c"}
```
正确解析为：
```json
{"message":"Hello世界"}
```

## 运行测试

```bash
# 编译项目
mvn compile

# 运行测试
mvn test

# 运行示例
mvn exec:java -Dexec.mainClass="com.weisanju.jsonrepair.JsonRepairTest"
```

## 与Python版本的差异

1. **API设计**: Java版本采用了更符合Java习惯的API设计
2. **类型系统**: 充分利用了Java的强类型系统
3. **异常处理**: 使用Java的异常处理机制
4. **性能优化**: 针对Java平台进行了性能优化
5. **依赖管理**: 使用Maven进行依赖管理

## 许可证

本项目遵循与原Python版本相同的许可证。
