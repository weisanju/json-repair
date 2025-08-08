package io.github.weisanju.jsonrepair;

/**
 * 字符串解析器类
 * 用于解析JSON中的字符串，包括各种修复情况
 */
public class ParseString {
    
    private ParseString() {
        // 工具类，不允许实例化
    }
    
    /**
     * 解析字符串
     * @param parser JSON解析器
     * @return 解析结果
     */
    public static Object parseString(JSONParser parser) {
        // 检查是否为注释
        String charAt = parser.getCharAt();
        if ("#".equals(charAt) || "/".equals(charAt)) {
            return ParseComment.parseComment(parser);
        }
        
        // 跳过非字母数字字符
        while (charAt != null && !Constants.STRING_DELIMITERS.contains(charAt) && !Character.isLetterOrDigit(charAt.charAt(0))) {
            parser.incrementIndex(1);
            charAt = parser.getCharAt();
        }
        
        if (charAt == null) {
            return "";
        }
        
        // 确定字符串分隔符
        String leftDelimiter = "\"";
        String rightDelimiter = "\"";
        boolean missingQuotes = false;
        
        if ("'".equals(charAt)) {
            leftDelimiter = rightDelimiter = "'";
        } else if ("\u201C".equals(charAt)) {
            leftDelimiter = "\u201C";
            rightDelimiter = "\u201D";
        } else if (Character.isLetterOrDigit(charAt.charAt(0))) {
            // 可能是布尔值或null，或者缺少引号的字符串
            if (("t".equals(charAt) || "f".equals(charAt) || "n".equals(charAt)) && 
                parser.context.getCurrent() != JsonContext.ContextValues.OBJECT_KEY) {
                Object value = ParseBooleanOrNull.parseBooleanOrNull(parser);
                if (!"".equals(value)) {
                    return value;
                }
            }
            parser.log("解析字符串时发现字面量而不是引号");
            missingQuotes = true;
        }
        
        if (!missingQuotes) {
            parser.incrementIndex(1);
        }
        
        // 处理空字符串和特殊情况
        String nextChar = parser.getCharAt();
        if (Constants.STRING_DELIMITERS.contains(nextChar) && nextChar.equals(leftDelimiter)) {
            // 检查是否为空字符串
            if ((parser.context.getCurrent() == JsonContext.ContextValues.OBJECT_KEY && 
                 "}".equals(parser.getCharAt(1))) ||
                (parser.context.getCurrent() == JsonContext.ContextValues.OBJECT_VALUE && 
                 (",".equals(parser.getCharAt(1)) || "}".equals(parser.getCharAt(1))))) {
                parser.incrementIndex(1);
                return "";
            }
            
            // 检查是否为双引号
            if (leftDelimiter.equals(parser.getCharAt(1))) {
                parser.log("解析字符串时发现有效的双引号开始");
                parser.incrementIndex(1);
            }
        }
        
        // 解析字符串内容
        StringBuilder stringAcc = new StringBuilder();
        boolean inEscape = false;
        
        while (true) {
            charAt = parser.getCharAt();
            
            if (charAt == null) {
                // 文件结尾，结束字符串
                parser.log("字符串解析遇到文件结尾");
                break;
            }
            
            // 处理缺少引号的情况
            if (missingQuotes && parser.context.getCurrent() == JsonContext.ContextValues.OBJECT_KEY && 
                (":".equals(charAt) || Character.isWhitespace(charAt.charAt(0)))) {
                parser.log("在对象键上下文中解析缺少左分隔符的字符串时，找到了:，在此停止");
                break;
            }
            
            // 处理对象值中的特殊情况
            if (!parser.streamStable && parser.context.getCurrent() == JsonContext.ContextValues.OBJECT_VALUE && 
                (",".equals(charAt) || "}".equals(charAt))) {
                // 检查是否缺少右分隔符
                int i = parser.skipToCharacter(rightDelimiter, 1);
                String nextC = parser.getCharAt(i);
                if (nextC != null) {
                    i++;
                    // 跳过空白字符
                    i += parser.skipWhitespacesAt(i, false);
                    nextC = parser.getCharAt(i);
                    if (nextC == null || ",".equals(nextC) || "}".equals(nextC)) {
                        // 找到了正确的结束分隔符
                        break;
                    }
                }
            }
            
            if (inEscape) {
                // 处理转义字符
                switch (charAt) {
                    case "\\":
                    case "\"":
                    case "'":
                    case "/":
                        stringAcc.append(charAt);
                        break;
                    case "b":
                        stringAcc.append("\b");
                        break;
                    case "f":
                        stringAcc.append("\f");
                        break;
                    case "n":
                        stringAcc.append("\n");
                        break;
                    case "r":
                        stringAcc.append("\r");
                        break;
                    case "t":
                        stringAcc.append("\t");
                        break;
                    case "u":
                        // 处理Unicode转义
                        String unicode = parseUnicode(parser);
                        if (unicode != null) {
                            stringAcc.append(unicode);
                        }
                        break;
                    default:
                        // 无效的转义字符，保留原字符
                        stringAcc.append("\\").append(charAt);
                        break;
                }
                inEscape = false;
            } else if ("\\".equals(charAt)) {
                inEscape = true;
            } else if (rightDelimiter.equals(charAt)) {
                // 找到结束引号
                parser.incrementIndex(1);
                break;
            } else if (Constants.STRING_DELIMITERS.contains(charAt)) {
                // 遇到其他引号，可能是错误的
                parser.log("字符串中遇到意外的引号字符");
                break;
            } else {
                // 普通字符
                stringAcc.append(charAt);
            }
            
            parser.incrementIndex(1);
        }
        
        return stringAcc.toString();
    }
    
    /**
     * 解析Unicode转义序列
     * @param parser JSON解析器
     * @return Unicode字符
     */
    private static String parseUnicode(JSONParser parser) {
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            String charAt = parser.getCharAt(i + 1);
            if (charAt == null || !isHexDigit(charAt.charAt(0))) {
                return null;
            }
            hex.append(charAt);
        }
        
        try {
            int codePoint = Integer.parseInt(hex.toString(), 16);
            parser.incrementIndex(4);
            return new String(Character.toChars(codePoint));
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    /**
     * 检查是否为十六进制数字
     * @param c 字符
     * @return 是否为十六进制数字
     */
    private static boolean isHexDigit(char c) {
        return Character.isDigit(c) || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
    }
}
