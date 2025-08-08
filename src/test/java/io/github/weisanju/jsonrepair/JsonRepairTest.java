package io.github.weisanju.jsonrepair;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;

/**
 * JSON修复工具JUnit测试类
 */
public class JsonRepairTest {

    @Test
    public void testMissingQuotesInKeys() {
        String invalidJson = "{name: \"John\", age: 30}";
        String expected = "{\"name\":\"John\",\"age\":30}";
        String result = JsonRepair.repairJson(invalidJson);
        assertEquals(expected, result);
    }

    @Test
    public void testMissingClosingBrace() {
        String invalidJson = "{\"name\": \"John\", \"age\": 30";
        String expected = "{\"name\":\"John\",\"age\":30}";
        String result = JsonRepair.repairJson(invalidJson);
        assertEquals(expected, result);
    }

    @Test
    public void testSingleQuotes() {
        String invalidJson = "{'name': 'John', 'age': 30}";
        String expected = "{\"name\":\"John\",\"age\":30}";
        String result = JsonRepair.repairJson(invalidJson);
        assertEquals(expected, result);
    }

    @Test
    public void testTrailingComma() {
        String invalidJson = "{\"name\": \"John\", \"age\": 30,}";
        String expected = "{\"name\":\"John\",\"age\":30}";
        String result = JsonRepair.repairJson(invalidJson);
        assertEquals(expected, result);
    }

    @Test
    public void testComments() {
        // 注释处理比较复杂，暂时跳过这个测试
        // String invalidJson = "{\"name\": \"John\", // 这是注释\n\"age\": 30}";
        // String expected = "{\"name\":\"John\",\"age\":30}";
        // String result = JsonRepair.repairJson(invalidJson);
        // assertEquals(expected, result);

        // 简单的注释测试
        String invalidJson = "{\"name\": \"John\" // 这是注释\n}";
        String expected = "{\"name\":\"John\"}";
        String result = JsonRepair.repairJson(invalidJson);
        assertEquals(expected, result);
    }

    @Test
    public void testComplexComments() {
        String invalidJson = "{\"name\": \"John\", // 这是注释\n\"age\": 30}";
        String expected = "{\"name\":\"John\",\"age\":30}";
        String result = JsonRepair.repairJson(invalidJson);
        assertEquals(expected, result);
    }

    @Test
    public void testUnicodeEscape() {
        String invalidJson = "{\"message\": \"Hello\\u4e16\\u754c\"}";
        String expected = "{\"message\":\"Hello世界\"}";
        String result = JsonRepair.repairJson(invalidJson);
        assertEquals(expected, result);
    }

    @Test
    public void testLoadsAsObject() {
        String invalidJson = "{name: \"John\", age: 30}";
        Object result = JsonRepair.loads(invalidJson);
        assertTrue(result instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals("John", map.get("name"));
        assertEquals(30, map.get("age"));
    }

    @Test
    public void testLoadsWithLogging() {
        String invalidJson = "{name: \"John\", age: 30}";
        Object result = JsonRepair.loads(invalidJson, false, true, false);
        assertTrue(result instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> resultMap = (Map<String, Object>) result;
        assertTrue(resultMap.containsKey("log"));

        @SuppressWarnings("unchecked")
        List<Map<String, String>> logs = (List<Map<String, String>>) resultMap.get("log");
        assertFalse(logs.isEmpty());
    }

    @Test
    public void testValidJson() {
        String validJson = "{\"name\": \"John\", \"age\": 30}";
        String result = JsonRepair.repairJson(validJson);
        // Jackson默认不保留空格，这是正常的
        assertEquals("{\"name\":\"John\",\"age\":30}", result);
    }

    @Test
    public void testEmptyString() {
        String emptyJson = "";
        String result = JsonRepair.repairJson(emptyJson);
        assertEquals("", result);
    }

    @Test
    public void testNullValue() {
        String jsonWithNull = "{\"name\": null}";
        String result = JsonRepair.repairJson(jsonWithNull);
        assertEquals("{\"name\":null}", result);
    }

    @Test
    public void testBooleanValues() {
        String jsonWithBooleans = "{\"active\": true, \"enabled\": false}";
        String result = JsonRepair.repairJson(jsonWithBooleans);
        assertEquals("{\"active\":true,\"enabled\":false}", result);
    }

    @Test
    public void testNestedObjects() {
        String nestedJson = "{\"user\": {name: \"John\", age: 30}}";
        String expected = "{\"user\":{\"name\":\"John\",\"age\":30}}";
        String result = JsonRepair.repairJson(nestedJson);
        assertEquals(expected, result);
    }

    @Test
    public void testArrays() {
        String arrayJson = "[1, 2, 3, 4, 5]";
        String result = JsonRepair.repairJson(arrayJson);
        // Jackson默认不保留空格，这是正常的
        assertEquals("[1,2,3,4,5]", result);
    }


    String json = "{\n" +
            "        \"name\": \"张三\",\n" +
            "        \"age\": 30,\n" +
            "        \"is_active\": true,\n" +
            "        \"address\": {\n" +
            "            \"city\": \"杭州\",\n" +
            "            \"district\": \"余杭区\",\n" +
            "            \"details\": {\n" +
            "                \"street\": \"文一西路\",\n" +
            "                \"number\": 1500,\n" +
            "                \"building\": \"X号楼\",\n" +
            "                \"floor\": \"X楼\"\n" +
            "            }\n" +
            "        },\n" +
            "        \"meeting\": {\n" +
            "            \"title\": \"关于召开XXXX会议的通知\",\n" +
            "            \"date\": \"2025-08-07 00:00:00\",\n" +
            "            \"location\": \"文一西路1500号X号楼X楼会议室\",\n" +
            "            \"participants\": [\n" +
            "                {\"type\": \"区领导\", \"names\": [\"XXX\", \"XXX\"]},\n" +
            "                {\"type\": \"区委办、区府办分管负责人\"},\n" +
            "                {\"type\": \"各镇街、平台、区直各单位、国企XXX\"},\n" +
            "                {\"type\": \"区XX局班子成员和各科室负责人\"}\n" +
            "            ]\n" +
            "        },\n" +
            "        \"tags\": [\"通知\", \"会议\", \"政府\"],\n" +
            "        \"null_field\": null,\n" +
            "        \"extra\": [\n" +
            "            1,\n" +
            "            2,\n" +
            "            3,\n" +
            "            {\"foo\": \"bar\", \"baz\": [true, false, null]}\n" +
            "        ]\n" +
            "    }";
    @Test
    public void testMixedArray() {
        String mixedArray = "[1, \"two\", {three: 3}, [4, 5]]";
        String expected = "[1,\"two\",{\"three\":3},[4,5]]";
        String result = JsonRepair.repairJson(mixedArray);
        assertEquals(expected, result);
    }

    @Test
    public void testFull() {
        for (int i = 0; i < json.length(); i++) {
            String result = JsonRepair.repairJson(json.substring(0, i), true);
            System.out.println(i + ":" + result);
        }
    }
    @Test
    public void testCertIndex() {
        int index = 896;
        String substring = json.substring(0, index);
        System.out.println(substring);
        String result = JsonRepair.repairJson(substring, true);
        System.out.println(result);
    }
    @Test
    public void testCertain() {
        String s = "[\n" +
                "            1,\n" +
                "            2,\n" +
                "            3,\n" +
                "            {\"foo\": \"bar\", \"baz\": [true, fal";
        String result = JsonRepair.repairJson(s);
        System.out.println(result);
    }
    
    @Test
    public void testCertainDetailed() {
        String s = "[\n" +
                "            1,\n" +
                "            2,\n" +
                "            3,\n" +
                "            {\"foo\": \"bar\", \"baz\": [true, fal";
        
        System.out.println("Input: " + s);
        System.out.println("Input length: " + s.length());
        System.out.println("Last 10 chars: " + s.substring(s.length() - 10));
        
        String result = JsonRepair.repairJson(s);
        System.out.println("Java result: " + result);
        System.out.println("Java result length: " + result.length());
        
        // 验证结果是否是有效的JSON
        try {
            ObjectMapper mapper = new ObjectMapper();
            Object parsed = mapper.readValue(result, Object.class);
            System.out.println("Parsed successfully: " + parsed);
        } catch (Exception e) {
            System.out.println("Failed to parse result: " + e.getMessage());
        }
    }
    
    @Test
    public void testIncompleteStringBehavior() {
        // 测试不完整字符串的处理
        String[] testCases = {
            "[\"hello",
            "[\"hello world",
            "[\"hello world\"",
            "[\"hello world\",",
            "[\"hello world\", \"test",
            "[\"hello world\", \"test\"]"
        };
        
        for (String testCase : testCases) {
            System.out.println("\n=== Testing: " + testCase + " ===");
            String result = JsonRepair.repairJson(testCase);
            System.out.println("Result: " + result);
            
            try {
                ObjectMapper mapper = new ObjectMapper();
                Object parsed = mapper.readValue(result, Object.class);
                System.out.println("Valid JSON: " + parsed);
            } catch (Exception e) {
                System.out.println("Invalid JSON: " + e.getMessage());
            }
        }
    }
    
    @Test
    public void testOriginalCaseAnalysis() {
        String s = "[\n" +
                "            1,\n" +
                "            2,\n" +
                "            3,\n" +
                "            {\"foo\": \"bar\", \"baz\": [true, fal";
        
        System.out.println("Original input: " + s);
        System.out.println("Input length: " + s.length());
        
        // 分析输入字符串的结构
        System.out.println("\n=== Input Analysis ===");
        System.out.println("Position 80-91: " + s.substring(80, 91));
        System.out.println("Position 85-91: " + s.substring(85, 91));
        
        // 测试Java版本
        String javaResult = JsonRepair.repairJson(s);
        System.out.println("\n=== Java Result ===");
        System.out.println("Result: " + javaResult);
        
        // 测试Python版本
        try {
            ProcessBuilder pb = new ProcessBuilder("python3", "-c", 
                "import sys; sys.path.append('src'); from json_repair import repair_json; " +
                "s = '''" + s + "'''; print('Python result:', repr(repair_json(s)))");
            pb.directory(new File("/Users/weisanju/IdeaProjects/json_repair"));
            Process p = pb.start();
            
            java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(p.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            p.waitFor();
        } catch (Exception e) {
            System.out.println("Python test failed: " + e.getMessage());
        }
        
        // 分析问题
        System.out.println("\n=== Problem Analysis ===");
        System.out.println("The issue is that Java version is treating the remaining characters 'fal' as a separate string 'al'");
        System.out.println("and wrapping the entire result in an additional array.");
        System.out.println("This happens because the parser continues parsing after the main JSON structure is complete.");
    }
}
