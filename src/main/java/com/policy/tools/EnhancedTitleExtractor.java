package com.policy.tools;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class EnhancedTitleExtractor {
    
    // 有效的政策类型
    private final Set<String> validPolicyTypes = new HashSet<>();
    
    public EnhancedTitleExtractor() {
        initializePolicyTypes();
    }

    private void initializePolicyTypes() {
        validPolicyTypes.addAll(Arrays.asList(
            "通知", "意见", "办法", "规划", "方案", "规定", "细则", 
            "条例", "公告", "通告", "批复", "决定","函"
        ));
    }

    /**
     * 主方法：提取政策标题
     */
    public String extractTitle(String content, String fileName) {
        System.out.println("处理文件: " + fileName);
        
        if (content == null || content.trim().isEmpty()) {
            String result = extractTitleFromFileName(fileName);
            System.out.println("使用文件名作为标题: " + result);
            return result;
        }
        
        String cleanedContent = preprocessContent(content);
        String[] lines = cleanedContent.split("\n");
        
        // 1. 首要策略：文号锚点法
        String titleByDocumentNumber = extractTitleByDocumentNumberAnchor(lines, fileName);
        if (titleByDocumentNumber != null) {
            return titleByDocumentNumber;
        }
        
        // 2. 备选策略：取第一行合理内容
        String firstLineTitle = extractTitleFromFirstLine(lines);
        if (firstLineTitle != null) {
            return firstLineTitle;
        }
        
        // 3. 最终备选：使用文件名
        return extractTitleFromFileName(fileName);
    }

    /**
     * 核心策略：以文号为锚点，取前一行作为标题
     */
    private String extractTitleByDocumentNumberAnchor(String[] lines, String fileName) {
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            
            if (isDocumentNumberLine(line)) {
                System.out.println("发现文号行: " + line);
                
                if (i > 0) {
                    String candidateTitle = lines[i-1].trim();
                    System.out.println("候选标题: " + candidateTitle);
                    
                    if (isValidPolicyTitle(candidateTitle)) {
                        System.out.println("确认为有效标题: " + candidateTitle);
                        return candidateTitle;
                    } else {
                        System.out.println("标题验证失败: " + candidateTitle);
                    }
                }
            }
        }
        return null;
    }

    /**
     * 文号行检测
     */
    private boolean isDocumentNumberLine(String text) {
        if (text == null || text.trim().isEmpty()) return false;
        return text.matches(".*[〔(\\[]?\\d{4}[〕)\\]]?\\d+号.*");
    }

    /**
     * 新的标题验证方法 - 基于格式解析
     */
    private boolean isValidPolicyTitle(String text) {
        // 先用新方法解析
        ParsedTitle parsed = parseTitleByStructure(text);
        if (parsed != null) {
            System.out.println("格式解析成功 - 发布单位: " + parsed.getPublishUnit() + ", 政策类型: " + parsed.getPolicyType());
            return true;
        }
        
        // 如果新方法失败，使用备选验证
        return fallbackTitleValidation(text);
    }

    /**
     * 基于政策文件格式解析标题
     */
    private ParsedTitle parseTitleByStructure(String title) {
        if (title == null || !title.contains("关于") || !title.contains("的")) {
            return null;
        }
        
        int aboutIndex = title.indexOf("关于");
        int deIndex = title.lastIndexOf("的");
        
        // 基本验证
        if (aboutIndex <= 0 || deIndex <= aboutIndex + 2 || deIndex >= title.length() - 1) {
            return null;
        }
        
        // 提取各部分
        String publishUnit = title.substring(0, aboutIndex).trim();
        String policyTheme = title.substring(aboutIndex + 2, deIndex).trim();
        String policyType = title.substring(deIndex + 1).trim();
        
        // 验证政策类型是否合理
        if (!isValidPolicyType(policyType)) {
            return null;
        }
        
        return new ParsedTitle(publishUnit, policyTheme, policyType, title);
    }

    /**
     * 验证政策类型
     */
    private boolean isValidPolicyType(String policyType) {
        for (String type : validPolicyTypes) {
            if (policyType.contains(type)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 备选验证逻辑
     */
    private boolean fallbackTitleValidation(String text) {
        if (text == null || text.trim().isEmpty()) return false;
        if (text.length() < 5 || text.length() > 200) return false;
        
        // 情况1：包含"关于"的政策文件格式
        boolean hasAboutFormat = text.contains("关于") && 
                                (text.contains("通知") || text.contains("意见"));
        
        // 情况2：直接的政策名称格式（新增）
        boolean hasDirectPolicyFormat = text.contains("办法") || 
                                    text.contains("条例") || 
                                    text.contains("规定") ||
                                    text.contains("细则") ||
                                    text.contains("规划") ||
                                    text.contains("方案");
        
        boolean notExcluded = !text.matches(".*[主办承办]单位.*") && 
                            !text.matches(".*新华社.*电.*");
        
        return (hasAboutFormat || hasDirectPolicyFormat) && notExcluded;
    }

    /**
     * 从第一行提取标题
     */
    private String extractTitleFromFirstLine(String[] lines) {
        if (lines.length == 0) return null;
        
        String firstLine = lines[0].trim();
        if (isValidPolicyTitle(firstLine)) {
            System.out.println("使用第一行作为标题: " + firstLine);
            return firstLine;
        }
        
        return null;
    }

    /**
     * 内容预处理
     */
    private String preprocessContent(String content) {
        if (content == null) return "";
        
        String cleaned = content
            .replaceAll("^\\s*新华社[^，。]*?电\\s*", "")
            .replaceAll("^\\s*[主办承办]单位[：:][^\\n]+\\n", "")
            .replaceAll("^\\s*运行维护单位[：:][^\\n]+\\n", "")
            .replaceAll("^\\s*联系电话[：:][^\\n]+\\n", "");
        
        return cleaned.trim();
    }

    /**
     * 从文件名提取标题
     */
    private String extractTitleFromFileName(String fileName) {
        if (fileName == null) return "未知标题";
        
        String name = fileName.replaceFirst(".*[/\\\\]", "")
                             .replaceFirst("[.][^.]+$", "");
        
        name = name.replaceAll("^(附件|附录|补充)?\\d*[-_]?", "")
                   .replaceAll("[-_\\s]+$", "");
        
        return name.isEmpty() ? "未知标题" : name;
    }

    /**
     * 解析结果包装类
     */
    private static class ParsedTitle {
        private final String publishUnit;
        private final String policyTheme;
        private final String policyType;
        private final String fullTitle;
        
        public ParsedTitle(String publishUnit, String policyTheme, String policyType, String fullTitle) {
            this.publishUnit = publishUnit;
            this.policyTheme = policyTheme;
            this.policyType = policyType;
            this.fullTitle = fullTitle;
        }
        
        public String getPublishUnit() { return publishUnit; }
        public String getPolicyTheme() { return policyTheme; }
        public String getPolicyType() { return policyType; }
        public String getFullTitle() { return fullTitle; }
    }
}