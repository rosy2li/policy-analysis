package com.policy.tools;

import com.policy.model.Policy;
import com.policy.model.ProcessingStatus;
import com.policy.repository.PolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PolicyDataImporter implements CommandLineRunner {

    @Autowired
    private PolicyRepository policyRepository;
    
    @Autowired
    private EnhancedTitleExtractor titleExtractor;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== 政策数据增量导入工具启动 ===");
        
        // 扫描所有政策文件夹
        String chinaPolicyPath = "./policy_files/AIpolicytext-china";
        String australiaPolicyPath = "./policy_files/AIpolicytext-Australia";
        String usaPolicyPath = "./policy_files/AIpolicytext-USA";
        String francePolicyPath = "./policy_files/AIpolicytext-France";
        String germanyPolicyPath = "./policy_files/AIpolicytext-Germany";
        String italyPolicyPath = "./policy_files/AIpolicytext-Italy";
        String finlandPolicyPath = "./policy_files/AIpolicytext-Finland"; // 新增芬兰
        String greecePolicyPath = "./policy_files/AIpolicytext-Greece"; // 新增希腊
        String hungaryPolicyPath = "./policy_files/AIpolicytext-Hungary"; // 新增匈牙利
        String irelandPolicyPath = "./policy_files/AIpolicytext-Ireland"; // 新增爱尔兰
        String portugalPolicyPath = "./policy_files/AIpolicytext-Portugal"; // 新增葡萄牙
        String austriaPolicyPath = "./policy_files/Austria"; // 新增奥地利
        String belgiumPolicyPath = "./policy_files/Belgium"; // 新增比利时
        String bulgariaPolicyPath = "./policy_files/Bulgaria"; // 新增保加利亚
        String cyprusPolicyPath = "./policy_files/Cyprus"; // 新增塞浦路斯
        String latviaPolicyPath = "./policy_files/Latvia"; // 新增拉脱维亚
        String lithuaniaPolicyPath = "./policy_files/Lithuania"; // 新增立陶宛
        String luxembourgPolicyPath = "./policy_files/Luxembourg"; // 新增卢森堡
        String maltaPolicyPath = "./policy_files/Malta"; // 新增马耳他
        String netherlandsPolicyPath = "./policy_files/Netherlands"; // 新增荷兰
        String romaniaPolicyPath = "./policy_files/Romania"; // 新增罗马尼亚
        String slovakiaPolicyPath = "./policy_files/Slovakia"; // 新增斯洛伐克
        String sloveniaPolicyPath = "./policy_files/Slovenia"; // 新增斯洛文尼亚
        String spainPolicyPath = "./policy_files/Spain"; // 新增西班牙
        String swedenPolicyPath = "./policy_files/Sweden"; // 新增瑞典
        String switzerlandPolicyPath = "./policy_files/Switzerland"; // 新增瑞士
        String turkeyPolicyPath = "./policy_files/Turkey"; // 新增土耳其
        
        // 增量导入各国政策
        importPoliciesIncrementally(chinaPolicyPath, "中国");
        importPoliciesIncrementally(australiaPolicyPath, "澳大利亚");
        importPoliciesIncrementally(usaPolicyPath, "美国");
        importPoliciesIncrementally(francePolicyPath, "法国");
        importPoliciesIncrementally(germanyPolicyPath, "德国");
        importPoliciesIncrementally(italyPolicyPath, "意大利");
        importPoliciesIncrementally(finlandPolicyPath, "芬兰"); // 新增芬兰导入
        importPoliciesIncrementally(greecePolicyPath, "希腊"); // 新增希腊导入
        importPoliciesIncrementally(hungaryPolicyPath, "匈牙利"); // 新增匈牙利导入
        importPoliciesIncrementally(irelandPolicyPath, "爱尔兰"); // 新增爱尔兰导入
        importPoliciesIncrementally(portugalPolicyPath, "葡萄牙"); // 新增葡萄牙导入
        importPoliciesIncrementally(austriaPolicyPath, "奥地利"); // 新增奥地利导入
        importPoliciesIncrementally(belgiumPolicyPath, "比利时"); // 新增比利时导入
        importPoliciesIncrementally(bulgariaPolicyPath, "保加利亚"); // 新增保加利亚导入
        importPoliciesIncrementally(cyprusPolicyPath, "塞浦路斯"); // 新增塞浦路斯导入
        importPoliciesIncrementally(latviaPolicyPath, "拉脱维亚"); // 新增拉脱维亚导入
        importPoliciesIncrementally(lithuaniaPolicyPath, "立陶宛"); // 新增立陶宛导入
        importPoliciesIncrementally(luxembourgPolicyPath, "卢森堡"); // 新增卢森堡导入
        importPoliciesIncrementally(maltaPolicyPath, "马耳他"); // 新增马耳他导入
        importPoliciesIncrementally(netherlandsPolicyPath, "荷兰"); // 新增荷兰导入
        importPoliciesIncrementally(romaniaPolicyPath, "罗马尼亚"); // 新增罗马尼亚导入
        importPoliciesIncrementally(slovakiaPolicyPath, "斯洛伐克"); // 新增斯洛伐克导入
        importPoliciesIncrementally(sloveniaPolicyPath, "斯洛文尼亚"); // 新增斯洛文尼亚导入
        importPoliciesIncrementally(spainPolicyPath, "西班牙"); // 新增西班牙导入
        importPoliciesIncrementally(swedenPolicyPath, "瑞典"); // 新增瑞典导入
        importPoliciesIncrementally(switzerlandPolicyPath, "瑞士"); // 新增瑞士导入
        importPoliciesIncrementally(turkeyPolicyPath, "土耳其"); // 新增土耳其导入
        
        System.out.println("=== 数据导入完成 ===");
        showImportStatistics();
    }
    
    /**
     * 增量导入政策文件 - 基于文件路径去重
     */
    public void importPoliciesIncrementally(String folderPath, String country) {
        File folder = new File(folderPath);
        
        if (!folder.exists()) {
            System.out.println(country + "政策文件夹不存在: " + folderPath);
            return;
        }
        
        System.out.println("扫描" + country + "政策文件夹: " + folder.getAbsolutePath());
        
        // 1. 扫描文件夹中的所有文件
        List<File> allFiles = scanPolicyFiles(folder);
        System.out.println("扫描到文件数量: " + allFiles.size());
        
        // 2. 获取数据库中已存在的文件路径
        Set<String> existingPaths = policyRepository.findAllFilePaths();
        System.out.println("数据库中已有文件: " + existingPaths.size());
        
        // 3. 找出新增文件
        List<File> newFiles = findNewFiles(allFiles, existingPaths);
        System.out.println("新增文件数量: " + newFiles.size());
        
        if (newFiles.isEmpty()) {
            System.out.println("没有发现新文件，跳过导入");
            return;
        }
        
        // 4. 导入新增文件
        int successCount = 0;
        int failCount = 0;
        
        for (File file : newFiles) {
            try {
                Policy policy = createPolicyFromFile(file, country);
                policyRepository.save(policy);
                successCount++;
                System.out.println("✅ 导入成功: " + file.getName());
            } catch (Exception e) {
                failCount++;
                System.out.println("❌ 导入失败: " + file.getName() + " - " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        System.out.println(country + "政策导入结果: 成功=" + successCount + ", 失败=" + failCount);
    }
    
    /**
     * 扫描政策文件文件夹
     */
    private List<File> scanPolicyFiles(File folder) {
        List<File> policyFiles = new ArrayList<>();
        
        if (!folder.exists() || !folder.isDirectory()) {
            return policyFiles;
        }
        
        File[] files = folder.listFiles();
        if (files == null) return policyFiles;
        
        for (File file : files) {
            if (file.isDirectory()) {
                // 递归扫描子文件夹
                policyFiles.addAll(scanPolicyFiles(file));
            } else if (file.isFile() && isSupportedFile(file)) {
                policyFiles.add(file);
            }
        }
        
        return policyFiles;
    }
    
    /**
     * 找出新增文件（数据库中不存在的）
     */
    private List<File> findNewFiles(List<File> allFiles, Set<String> existingPaths) {
        List<File> newFiles = new ArrayList<>();
        
        for (File file : allFiles) {
            String filePath = file.getAbsolutePath();
            
            // 检查这个文件路径是否已经在数据库中
            if (!existingPaths.contains(filePath)) {
                newFiles.add(file);
            } else {
                System.out.println("⏭️  跳过已存在: " + file.getName());
            }
        }
        
        return newFiles;
    }
    
    /**
     * 从文件创建政策对象
     */
    private Policy createPolicyFromFile(File file, String country) throws Exception {
        Policy policy = new Policy();
        
        // 设置文件信息
        policy.setFilePath(file.getAbsolutePath());
        policy.setFileSize(file.length());
        policy.setFileType(getFileExtension(file));
        policy.setSourceCountry(country);
        policy.setProcessingStatus(ProcessingStatus.PENDING);
        
        // 根据国家选择不同的处理逻辑
        if ("中国".equals(country)) {
            processChinesePolicy(policy, file);
        } else {
            // 统一处理所有外国政策（澳大利亚、美国等）
            processForeignPolicy(policy, file, country);
        }
        
        return policy;
    }
    
    /**
     * 处理中国政策文件
     */
    private void processChinesePolicy(Policy policy, File file) throws Exception {
        String content = readFileContent(file);
        
        // 使用增强标题提取器
        String title = titleExtractor.extractTitle(content, file.getName());
        policy.setTitle(title);
        
        // 从标题中提取发布单位
        String publishUnit = extractPublishUnitFromTitle(title);
        policy.setPublishUnit(publishUnit);
        
        // 提取发布时间
        policy.setPublishTime(extractPublishTime(content));
        
        policy.setContent(content);
        policy.setIsAttachment(isAttachmentFile(file.getName()));
        
        // 从标题中提取政策类型
        String policyType = extractPolicyTypeFromTitle(title);
        policy.setPolicyType(policyType);
        
        policy.setProcessingStatus(ProcessingStatus.COMPLETED);
    }
    
    /**
     * 处理所有外国政策文件
     */
    private void processForeignPolicy(Policy policy, File file, String country) throws Exception {
        String content = readFileContent(file);
        
        // 外国政策可能有不同的格式，需要特殊处理
        if (file.getName().toLowerCase().endsWith(".txt")) {
            // 假设是说明文件，包含结构化信息
            processForeignDescriptionFile(policy, content, file, country);
        } else {
            // PDF或其他格式文件
            processForeignPolicyFile(policy, content, file, country);
        }
    }

    /**
     * 处理外国说明文件（结构化信息）
     */
    private void processForeignDescriptionFile(Policy policy, String content, File file, String country) {
        // 1. title：删除最前面的数字
        String fileName = file.getName().replaceAll("^\\d+", "").replace(".txt", "").replace(".TXT", "");
        policy.setTitle(fileName.trim());
        
        // 2. publish_unit：提取"负责机构名称（英文）"到"关于政策倡议"之间的内容
        String publishUnit = extractFieldBetween(content, "负责机构名称（英文）", "关于政策倡议");
        // 新增：进一步清理发布单位
        publishUnit = cleanPublishUnit(publishUnit);
        String defaultUnit = getDefaultPublishUnit(country);
        policy.setPublishUnit(publishUnit.isEmpty() ? defaultUnit : publishUnit.trim());
        
        // 3. content：提取"倡议概述"到"负责机构名称（英文）"之间的内容
        String overview = extractFieldBetween(content, "倡议概述", "负责机构名称（英文）");
        policy.setContent(overview.isEmpty() ? content : overview.trim());
        
        // 4. publish_time：提取"开始年份"到"结束年份:"之间的年份
        String startYear = extractFieldBetween(content, "开始年份", "结束年份:");
        policy.setPublishTime(parseYearToDate(startYear));
        
        // 5. policy_type：提取"类别:"到"倡议类型"或"参与组织"之间的内容
        String policyType = extractFieldBetween(content, "类别:", "倡议类型");
        if (policyType.isEmpty()) {
            policyType = extractFieldBetween(content, "类别:", "参与组织");
        }
        // 新增：清理政策类型
        policyType = cleanPolicyType(policyType);
        policy.setPolicyType(policyType.isEmpty() ? "政策倡议" : policyType.trim());
        
        policy.setIsAttachment(false);
        policy.setProcessingStatus(ProcessingStatus.COMPLETED);
    }

    /**
     * 处理外国政策文件（PDF等）
     */
    private void processForeignPolicyFile(Policy policy, String content, File file, String country) {
        // 对于PDF文件，使用文件名作为标题，删除前面的数字
        String title = file.getName().replaceAll("^\\d+", "")
                                .replace(".pdf", "").replace(".PDF", "")
                                .replace(".docx", "").replace(".DOCX", "");
        policy.setTitle(title.trim());
        
        String defaultUnit = getDefaultPublishUnit(country);
        policy.setPublishUnit(defaultUnit);
        policy.setPublishTime(new java.sql.Date(System.currentTimeMillis()));
        policy.setContent(content);
        policy.setPolicyType("政策文件");
        policy.setIsAttachment(false);
        policy.setProcessingStatus(ProcessingStatus.COMPLETED);
    }

    /**
     * 根据国家获取默认发布单位
     */
    private String getDefaultPublishUnit(String country) {
        switch (country) {
            case "中国":
                return "国务院";
            case "澳大利亚":
                return "澳大利亚政府";
            case "美国":
                return "U.S. Government";
            case "法国":
                return "French Government";
            case "德国":
                return "German Government";
            case "意大利":
                return "Italian Government";
            case "芬兰":
                return "Finnish Government";
            case "希腊":
                return "Greek Government";
            case "匈牙利":
                return "Hungarian Government";
            case "爱尔兰":
                return "Irish Government";
            case "葡萄牙":
                return "Portuguese Government";
            case "奥地利":
                return "Austrian Government";
            case "比利时":
                return "Belgian Government";
            case "保加利亚":
                return "Bulgarian Government";
            case "塞浦路斯":
                return "Cypriot Government";
            case "拉脱维亚":
                return "Latvian Government";
            case "立陶宛":
                return "Lithuanian Government";
            case "卢森堡":
                return "Luxembourg Government";
            case "马耳他":
                return "Maltese Government";
            case "荷兰":
                return "Dutch Government";
            case "罗马尼亚":
                return "Romanian Government";
            case "斯洛伐克":
                return "Slovak Government";
            case "斯洛文尼亚":
                return "Slovenian Government";
            case "西班牙":
                return "Spanish Government";
            case "瑞典":
                return "Swedish Government";
            case "瑞士":
                return "Swiss Government";
            case "土耳其":
                return "Turkish Government";
            default:
                return country + "政府";
        }
    }

    /**
     * 清理发布单位名称 - 截取到特定后缀之前，并限制长度
     */
    private String cleanPublishUnit(String publishUnit) {
        if (publishUnit == null || publishUnit.trim().isEmpty()) {
            return "";
        }
        
        String unit = publishUnit.trim();
        
        // 政府单位后缀列表
        String[] governmentSuffixes = {
            "部", "司", "组织", "局", "厅", "院", "委员会", "办公室", "署", "处", 
            "Department", "Ministry", "Bureau", "Agency", "Office", "Commission",
            "Organization", "Council", "Committee", "Secretariat"
        };
        
        // 查找最早出现的后缀位置
        int minIndex = Integer.MAX_VALUE;
        for (String suffix : governmentSuffixes) {
            int index = unit.indexOf(suffix);
            if (index != -1 && index < minIndex) {
                minIndex = index + suffix.length(); // 包含后缀本身
            }
        }
        
        String result;
        if (minIndex != Integer.MAX_VALUE && minIndex < unit.length()) {
            result = unit.substring(0, minIndex).trim();
        } else {
            result = unit;
        }
        
        // 添加长度限制，确保不超过数据库字段长度
        if (result.length() > 200) {
            result = result.substring(0, 200);
        }
        
        return result;
    }

    /**
     * 清理政策类型 - 删除"国家-人工智能"等特定字符串，并限制长度
     */
    private String cleanPolicyType(String policyType) {
        if (policyType == null || policyType.trim().isEmpty()) {
            return "";
        }
        
        String type = policyType.trim();
        
        // 要删除的特定字符串
        String[] removePatterns = {
            "国家 – 人工智能", "国家- AI", "National-AI", "National-Artificial Intelligence"
        };
        
        for (String pattern : removePatterns) {
            type = type.replace(pattern, "").trim();
        }
        
        // 添加长度限制
        if (type.length() > 100) {
            type = type.substring(0, 100);
        }
        
        return type;
    }


    
    /**
     * 从文本内容中提取字段
     */
    private String extractField(String content, String fieldName) {
        try {
            Pattern pattern = Pattern.compile(fieldName + "\\s*(.*?)(?=\\n[A-Z]|$)", Pattern.DOTALL);
            Matcher matcher = pattern.matcher(content);
            if (matcher.find()) {
                return matcher.group(1).trim();
            }
        } catch (Exception e) {
            // 忽略解析错误
        }
        return "";
    }

    /**
     * 提取两个标记之间的内容（新增方法）
     */
    private String extractFieldBetween(String content, String startMarker, String endMarker) {
        try {
            int startIndex = content.indexOf(startMarker);
            if (startIndex == -1) return "";
            
            startIndex += startMarker.length();
            int endIndex = content.indexOf(endMarker, startIndex);
            
            if (endIndex == -1) {
                // 如果没有找到结束标记，提取到下一个标记或文件末尾
                endIndex = content.length();
            }
            
            String fieldContent = content.substring(startIndex, endIndex).trim();
            
            // 清理内容：移除多余的空行和空格
            return fieldContent.replaceAll("\\n\\s*\\n", "\n")
                            .replaceAll("^\\s+", "")
                            .replaceAll("\\s+$", "");
        } catch (Exception e) {
            return "";
        }
    }
    /**
     * 将年份转换为日期 - 增强年份提取
     */
    private java.sql.Date parseYearToDate(String yearContent) {
        try {
            if (yearContent != null && !yearContent.trim().isEmpty()) {
                // 从内容中提取4位数字年份
                Pattern yearPattern = Pattern.compile("\\b(19|20)\\d{2}\\b");
                Matcher matcher = yearPattern.matcher(yearContent);
                if (matcher.find()) {
                    int year = Integer.parseInt(matcher.group());
                    Calendar cal = Calendar.getInstance();
                    cal.set(year, 0, 1); // 设置为该年的1月1日
                    return new java.sql.Date(cal.getTimeInMillis());
                }
            }
        } catch (NumberFormatException e) {
            // 解析失败，使用默认日期
        }
        return new java.sql.Date(System.currentTimeMillis());
    }
    
    // ========== 以下是中国政策处理的原有方法 ==========
    
    /**
     * 从标题中提取发布单位
     */
    private String extractPublishUnitFromTitle(String title) {
        if (title == null || !title.contains("关于")) {
            return "国务院";
        }
        
        int aboutIndex = title.indexOf("关于");
        if (aboutIndex > 0) {
            String publishUnit = title.substring(0, aboutIndex).trim();
            if (isValidGovernmentUnit(publishUnit)) {
                return publishUnit;
            }
        }
        
        return "国务院";
    }
    
    /**
     * 验证是否为有效的政府单位
     */
    private boolean isValidGovernmentUnit(String unit) {
        if (unit == null || unit.trim().isEmpty()) return false;
        
        String[] governmentSuffixes = {
            "部", "厅", "院", "局", "室", "司", "委", "办", "署", "会", "处", "科", "股"
        };
        
        for (String suffix : governmentSuffixes) {
            if (unit.endsWith(suffix)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 从标题中提取政策类型
     */
    private String extractPolicyTypeFromTitle(String title) {
        if (title == null || !title.contains("的")) {
            return "其他";
        }
        
        int deIndex = title.lastIndexOf("的");
        if (deIndex < title.length() - 1) {
            return title.substring(deIndex + 1).trim();
        }
        
        return "其他";
    }
    
    private java.sql.Date extractPublishTime(String content) {
        Pattern pattern = Pattern.compile("(\\d{4})[-年.](\\d{1,2})[-月.](\\d{1,2})");
        Matcher matcher = pattern.matcher(content);
        
        if (matcher.find()) {
            try {
                String dateStr = matcher.group().replace("年", "-").replace("月", "-").replace(".", "-");
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                Date date = format.parse(dateStr);
                return new java.sql.Date(date.getTime());
            } catch (Exception e) {
                // 解析失败
            }
        }
        
        return new java.sql.Date(System.currentTimeMillis());
    }
    
    // ========== 通用工具方法 ==========
    
    private String readFileContent(File file) throws Exception {
        if (file.getName().toLowerCase().endsWith(".txt")) {
            return new String(Files.readAllBytes(file.toPath()), "UTF-8");
        } else {
            return "文件类型: " + getFileExtension(file) + "\n文件路径: " + file.getAbsolutePath() + "\n暂不支持自动解析此格式文件内容";
        }
    }
    
    private boolean isSupportedFile(File file) {
        String name = file.getName().toLowerCase();
        // 确保支持 .txt 文件
        return name.endsWith(".txt");
    }
    
    private boolean isAttachmentFile(String fileName) {
        return fileName.toLowerCase().contains("附件") || 
               fileName.toLowerCase().contains("attachment") ||
               fileName.toLowerCase().contains("append");
    }
    
    private String getFileExtension(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf(".");
        return lastDot > 0 ? name.substring(lastDot + 1).toLowerCase() : "";
    }
    
    private void showImportStatistics() {
        long totalPolicies = policyRepository.count();
        long chinaPolicies = policyRepository.findBySourceCountry("中国").size();
        long australiaPolicies = policyRepository.findBySourceCountry("澳大利亚").size();
        long usaPolicies = policyRepository.findBySourceCountry("美国").size();
        long francePolicies = policyRepository.findBySourceCountry("法国").size();
        long germanyPolicies = policyRepository.findBySourceCountry("德国").size();
        long italyPolicies = policyRepository.findBySourceCountry("意大利").size();
        
        // 新增国家的统计
        long finlandPolicies = policyRepository.findBySourceCountry("芬兰").size();
        long greecePolicies = policyRepository.findBySourceCountry("希腊").size();
        long hungaryPolicies = policyRepository.findBySourceCountry("匈牙利").size();
        long irelandPolicies = policyRepository.findBySourceCountry("爱尔兰").size();
        long portugalPolicies = policyRepository.findBySourceCountry("葡萄牙").size();
        long austriaPolicies = policyRepository.findBySourceCountry("奥地利").size();
        long belgiumPolicies = policyRepository.findBySourceCountry("比利时").size();
        long bulgariaPolicies = policyRepository.findBySourceCountry("保加利亚").size();
        long cyprusPolicies = policyRepository.findBySourceCountry("塞浦路斯").size();
        long latviaPolicies = policyRepository.findBySourceCountry("拉脱维亚").size();
        long lithuaniaPolicies = policyRepository.findBySourceCountry("立陶宛").size();
        long luxembourgPolicies = policyRepository.findBySourceCountry("卢森堡").size();
        long maltaPolicies = policyRepository.findBySourceCountry("马耳他").size();
        long netherlandsPolicies = policyRepository.findBySourceCountry("荷兰").size();
        long romaniaPolicies = policyRepository.findBySourceCountry("罗马尼亚").size();
        long slovakiaPolicies = policyRepository.findBySourceCountry("斯洛伐克").size();
        long sloveniaPolicies = policyRepository.findBySourceCountry("斯洛文尼亚").size();
        long spainPolicies = policyRepository.findBySourceCountry("西班牙").size();
        long swedenPolicies = policyRepository.findBySourceCountry("瑞典").size();
        long switzerlandPolicies = policyRepository.findBySourceCountry("瑞士").size();
        long turkeyPolicies = policyRepository.findBySourceCountry("土耳其").size();
        
        long completedPolicies = policyRepository.findByProcessingStatus(ProcessingStatus.COMPLETED).size();
        
        System.out.println("=== 导入统计 ===");
        System.out.println("总政策数: " + totalPolicies);
        System.out.println("中国政策: " + chinaPolicies);
        System.out.println("澳大利亚政策: " + australiaPolicies);
        System.out.println("美国政策: " + usaPolicies);
        System.out.println("法国政策: " + francePolicies);
        System.out.println("德国政策: " + germanyPolicies);
        System.out.println("意大利政策: " + italyPolicies);
        
        // 输出新增国家的统计
        System.out.println("芬兰政策: " + finlandPolicies);
        System.out.println("希腊政策: " + greecePolicies);
        System.out.println("匈牙利政策: " + hungaryPolicies);
        System.out.println("爱尔兰政策: " + irelandPolicies);
        System.out.println("葡萄牙政策: " + portugalPolicies);
        System.out.println("奥地利政策: " + austriaPolicies);
        System.out.println("比利时政策: " + belgiumPolicies);
        System.out.println("保加利亚政策: " + bulgariaPolicies);
        System.out.println("塞浦路斯政策: " + cyprusPolicies);
        System.out.println("拉脱维亚政策: " + latviaPolicies);
        System.out.println("立陶宛政策: " + lithuaniaPolicies);
        System.out.println("卢森堡政策: " + luxembourgPolicies);
        System.out.println("马耳他政策: " + maltaPolicies);
        System.out.println("荷兰政策: " + netherlandsPolicies);
        System.out.println("罗马尼亚政策: " + romaniaPolicies);
        System.out.println("斯洛伐克政策: " + slovakiaPolicies);
        System.out.println("斯洛文尼亚政策: " + sloveniaPolicies);
        System.out.println("西班牙政策: " + spainPolicies);
        System.out.println("瑞典政策: " + swedenPolicies);
        System.out.println("瑞士政策: " + switzerlandPolicies);
        System.out.println("土耳其政策: " + turkeyPolicies);
        
        System.out.println("处理完成: " + completedPolicies);
        System.out.println("=================");
    }
}